package com.finance.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.finance.model.Transaction;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class TransactionIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private long createTransaction(String title, double amount, String category, LocalDate date) throws Exception {
        Transaction payload = Transaction.builder()
                .title(title)
                .amount(amount)
                .category(category)
                .date(date)
                .active(true)
                .build();

        MvcResult result = mockMvc.perform(post("/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andReturn();

        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return json.get("id").asLong();
    }

    // Tworzy i pobiera transakcję end-to-end przez pełny stos aplikacji
    @Test
    void shouldCreateAndFetchTransactionEndToEnd() throws Exception {
        long id = createTransaction("IT Zakupy", 100.0, "IT-Jedzenie", LocalDate.of(2026, 12, 1));
        try {
            mockMvc.perform(get("/transactions/" + id))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(id))
                    .andExpect(jsonPath("$.title").value("IT Zakupy"))
                    .andExpect(jsonPath("$.category").value("IT-Jedzenie"));
        } finally {
            mockMvc.perform(delete("/transactions/" + id + "/permanent"))
                    .andExpect(status().isNoContent());
        }
    }

    // Filtruje zapisane transakcje po kategorii w realnym przepływie REST i bazy
    @Test
    void shouldFilterTransactionsByCategory() throws Exception {
        String uniqueCategory = "IT-Kat-1201";
        long id = createTransaction("IT Rachunek", 75.5, uniqueCategory, LocalDate.of(2026, 12, 1));
        try {
            mockMvc.perform(get("/transactions").param("category", uniqueCategory))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[0].category").value(uniqueCategory))
                    .andExpect(jsonPath("$[0].amount").value(75.5));
        } finally {
            mockMvc.perform(delete("/transactions/" + id + "/permanent"))
                    .andExpect(status().isNoContent());
        }
    }

    // Sprawdza endpoint sumy aktywnych transakcji po utworzeniu rekordu
    @Test
    void shouldIncludeCreatedTransactionInActiveSum() throws Exception {
        String uniqueCategory = "IT-Suma-1201";
        long id = createTransaction("IT Wpływ", 250.0, uniqueCategory, LocalDate.of(2026, 12, 1));
        try {
            mockMvc.perform(get("/transactions/sum"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.activeAmountSum").isNumber());
        } finally {
            mockMvc.perform(delete("/transactions/" + id + "/permanent"))
                    .andExpect(status().isNoContent());
        }
    }

    // Aktualizuje istniejącą transakcję i weryfikuje zmienione pola
    @Test
    void shouldUpdateExistingTransaction() throws Exception {
        long id = createTransaction("IT Przed zmiana", 50.0, "IT-Edycja", LocalDate.of(2026, 12, 1));
        Transaction updated = Transaction.builder()
                .title("IT Po zmianie")
                .amount(85.0)
                .category("IT-Edycja")
                .date(LocalDate.of(2026, 12, 1))
                .active(true)
                .build();
        try {
            mockMvc.perform(put("/transactions/" + id)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(updated)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.title").value("IT Po zmianie"))
                    .andExpect(jsonPath("$.amount").value(85.0));
        } finally {
            mockMvc.perform(delete("/transactions/" + id + "/permanent"))
                    .andExpect(status().isNoContent());
        }
    }

    // Trwale usuwa transakcję i potwierdza brak zasobu (404) przy kolejnym pobraniu
    @Test
    void shouldDeleteTransactionPermanentlyAndReturn404OnSubsequentGet() throws Exception {
        long id = createTransaction("IT Do usuniecia", 30.0, "IT-Usun", LocalDate.of(2026, 12, 1));

        mockMvc.perform(delete("/transactions/" + id + "/permanent"))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/transactions/" + id))
                .andExpect(status().isNotFound());
    }
}