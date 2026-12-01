#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")"

if [ -z "${JAVA_HOME:-}" ] && [ -d /usr/lib/jvm/java-21-openjdk-amd64 ]; then
    export JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64
fi

PORT="${1:-4000}"
APP_URL="http://localhost:${PORT}"
LOG_FILE="/tmp/finance-demo.log"
JAR_FILE="target/Projekt-git-1.0-SNAPSHOT.jar"

for tool in docker mvn curl java python3; do
    if ! command -v "$tool" >/dev/null 2>&1; then
        echo "Błąd: brak wymaganego narzędzia: $tool" >&2
        exit 1
    fi
done

pass=0
fail=0

ok() {
    echo "  [OK]   $1"
    pass=$((pass + 1))
}

err() {
    echo "  [FAIL] $1" >&2
    fail=$((fail + 1))
}

assert_status() {
    local desc="$1"
    local expected="$2"
    local actual="$3"
    if [ "$actual" = "$expected" ]; then
        ok "$desc (HTTP $actual)"
    else
        err "$desc (oczekiwano HTTP $expected, otrzymano HTTP $actual)"
    fi
}

cleanup() {
    if [ -n "${APP_PID:-}" ]; then
        echo
        echo "Zatrzymywanie aplikacji (PID $APP_PID)..."
        kill "$APP_PID" 2>/dev/null || true
        wait "$APP_PID" 2>/dev/null || true
    fi
}
trap cleanup EXIT

echo "=================================================="
echo " DEMO APLIKACJI - KONTA I TRANSAKCJE"
echo "=================================================="
echo

echo "[1/4] Uruchamianie bazy MySQL w Dockerze..."
docker compose up -d

mysql_container="$(docker compose ps -q mysql)"
if [ -z "$mysql_container" ]; then
    echo "Błąd: nie znaleziono kontenera MySQL." >&2
    exit 1
fi

echo "      Czekam na gotowość MySQL..."
for _ in $(seq 1 60); do
    status="$(docker inspect -f '{{if .State.Health}}{{.State.Health.Status}}{{else}}{{.State.Status}}{{end}}' "$mysql_container" 2>/dev/null || true)"
    if [ "$status" = "healthy" ]; then
        echo "      MySQL jest gotowy."
        break
    fi
    sleep 2
done

echo "[2/4] Budowanie paczki aplikacji..."
mvn -q clean package -DskipTests

if [ ! -f "$JAR_FILE" ]; then
    echo "Błąd: nie znaleziono pliku JAR: $JAR_FILE" >&2
    exit 1
fi

echo "[3/4] Uruchamianie aplikacji na porcie ${PORT}..."
java -jar -Dserver.port="${PORT}" "$JAR_FILE" > "$LOG_FILE" 2>&1 &
APP_PID=$!

echo "      Czekam na gotowość aplikacji..."
for _ in $(seq 1 60); do
    if curl -sf "${APP_URL}/accounts" >/dev/null 2>&1; then
        echo "      Aplikacja uruchomiona na ${APP_URL}"
        break
    fi
    if ! kill -0 "$APP_PID" 2>/dev/null; then
        echo "Błąd: aplikacja nie uruchomiła się. Logi:" >&2
        cat "$LOG_FILE" >&2
        exit 1
    fi
    sleep 2
done

echo
echo "[4/4] Scenariusz testowy endpointów (/accounts oraz /transactions):"
echo "--------------------------------------------------"

echo "-> POST /accounts (utworzenie konta):"
resp="$(curl -s -w "\n%{http_code}" -X POST "${APP_URL}/accounts" \
    -H "Content-Type: application/json" \
    -d '{"accountNumber":"PL999888777","ownerName":"Piotr Wiśniewski","balance":3200.0,"currency":"EUR"}')"
code="$(printf '%s' "$resp" | tail -n 1)"
body="$(printf '%s' "$resp" | head -n -1)"
assert_status "POST /accounts" "201" "$code"
acc_id="$(printf '%s' "$body" | python3 -c "import sys,json; print(json.load(sys.stdin).get('id',''))" 2>/dev/null || echo "")"
if [ -n "$acc_id" ]; then
    ok "Utworzono konto o id=${acc_id}"
else
    err "Nie udało się pobrać id konta"
fi

echo "   Podgląd konta (GET /accounts/${acc_id}):"
curl -s "${APP_URL}/accounts/${acc_id}" | python3 -m json.tool 2>/dev/null || curl -s "${APP_URL}/accounts/${acc_id}"
echo

echo "-> POST /transactions (utworzenie transakcji):"
tresp="$(curl -s -w "\n%{http_code}" -X POST "${APP_URL}/transactions" \
    -H "Content-Type: application/json" \
    -d '{"title":"Przelew","amount":120.0,"category":"Rachunki","date":"2026-04-10"}')"
tcode="$(printf '%s' "$tresp" | tail -n 1)"
tbody="$(printf '%s' "$tresp" | head -n -1)"
assert_status "POST /transactions" "201" "$tcode"
tx_id="$(printf '%s' "$tbody" | python3 -c "import sys,json; print(json.load(sys.stdin).get('id',''))" 2>/dev/null || echo "")"
if [ -n "$tx_id" ]; then
    ok "Utworzono transakcję o id=${tx_id}"
else
    err "Nie udało się pobrać id transakcji"
fi

echo "   Podgląd transakcji (GET /transactions/${tx_id}):"
curl -s "${APP_URL}/transactions/${tx_id}" | python3 -m json.tool 2>/dev/null || curl -s "${APP_URL}/transactions/${tx_id}"
echo

echo "-> GET /accounts (lista kont):"
curl -s "${APP_URL}/accounts" | python3 -m json.tool 2>/dev/null || curl -s "${APP_URL}/accounts"
echo

echo "-> GET /accounts?currency=EUR (filtrowanie po walucie):"
ccode="$(curl -s -o /dev/null -w "%{http_code}" "${APP_URL}/accounts?currency=EUR")"
assert_status "GET /accounts?currency=EUR" "200" "$ccode"
curl -s "${APP_URL}/accounts?currency=EUR" | python3 -m json.tool 2>/dev/null || curl -s "${APP_URL}/accounts?currency=EUR"
echo

echo "-> GET /transactions?category=Rachunki (filtrowanie po kategorii):"
tccode="$(curl -s -o /dev/null -w "%{http_code}" "${APP_URL}/transactions?category=Rachunki")"
assert_status "GET /transactions?category=Rachunki" "200" "$tccode"
curl -s "${APP_URL}/transactions?category=Rachunki" | python3 -m json.tool 2>/dev/null || curl -s "${APP_URL}/transactions?category=Rachunki"
echo

echo "-> GET /transactions/sum (suma aktywnych transakcji):"
scode="$(curl -s -o /dev/null -w "%{http_code}" "${APP_URL}/transactions/sum")"
assert_status "GET /transactions/sum" "200" "$scode"
curl -s "${APP_URL}/transactions/sum" | python3 -m json.tool 2>/dev/null || curl -s "${APP_URL}/transactions/sum"
echo

echo "-> PUT /accounts/${acc_id} (aktualizacja konta):"
pcurl="$(curl -s -w "\n%{http_code}" -X PUT "${APP_URL}/accounts/${acc_id}" \
    -H "Content-Type: application/json" \
    -d '{"accountNumber":"PL999888777","ownerName":"Piotr Wiśniewski-Updated","balance":5000.0,"currency":"EUR"}')"
pcode="$(printf '%s' "$pcurl" | tail -n 1)"
assert_status "PUT /accounts/${acc_id}" "200" "$pcode"

echo "   Podgląd konta po aktualizacji (GET /accounts/${acc_id}):"
curl -s "${APP_URL}/accounts/${acc_id}" | python3 -m json.tool 2>/dev/null || curl -s "${APP_URL}/accounts/${acc_id}"
echo

echo "-> DELETE /accounts/${acc_id} (dezaktywacja konta):"
dcode="$(curl -s -o /dev/null -w "%{http_code}" -X DELETE "${APP_URL}/accounts/${acc_id}")"
assert_status "DELETE /accounts/${acc_id}" "204" "$dcode"

echo "   Podgląd konta po dezaktywacji (GET /accounts/${acc_id}):"
curl -s "${APP_URL}/accounts/${acc_id}" | python3 -m json.tool 2>/dev/null || curl -s "${APP_URL}/accounts/${acc_id}"
echo

echo "-> DELETE /transactions/${tx_id}/permanent (trwałe usunięcie transakcji):"
tdcode="$(curl -s -o /dev/null -w "%{http_code}" -X DELETE "${APP_URL}/transactions/${tx_id}/permanent")"
assert_status "DELETE /transactions/${tx_id}/permanent" "204" "$tdcode"

echo "   Potwierdzenie usunięcia transakcji (GET /transactions/${tx_id} - oczekiwany 404):"
curl -s -w "\nStatus: %{http_code}" "${APP_URL}/transactions/${tx_id}"
echo

echo
echo "=================================================="
echo " PODSUMOWANIE"
echo "=================================================="
echo "  Poprawne: ${pass}"
echo "  Błędne:   ${fail}"

if [ "$fail" -gt 0 ]; then
    echo "DEMO ZAKOŃCZONE Z BŁĘDAMI" >&2
    exit 1
else
    echo "DEMO ZAKOŃCZONE POMYŚLNIE"
fi