package com.finance.service;

import com.finance.model.Transaction;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class FinanceManager {

    private final List<Transaction> transactions = new ArrayList<>();

    public void addSampleData() {
        transactions.add(new Transaction("Sklep Spożywczy", 150.0, "Jedzenie", LocalDate.of(2026, 3, 1)));
        transactions.add(new Transaction("Paliwo", 250.0, "Transport", LocalDate.of(2026, 3, 2)));
        transactions.add(new Transaction("Kino", 60.0, "Rozrywka", LocalDate.of(2026, 3, 3)));
        transactions.add(new Transaction("Restauracja", 120.0, "Jedzenie", LocalDate.of(2026, 3, 4)));
        transactions.add(new Transaction("Bilet Autobusowy", 5.0, "Transport", LocalDate.of(2026, 3, 5)));
        transactions.add(new Transaction("Sklep Spożywczy", 45.0, "Jedzenie", LocalDate.of(2026, 3, 6)));
    }

    public List<Transaction> filterByCategory(String category) {
        return transactions.stream()
                .filter(t -> t.getCategory().equalsIgnoreCase(category))
                .collect(Collectors.toList());
    }

    public Map<String, Long> countCategoryOccurrences() {
        return transactions.stream()
                .map(Transaction::getCategory)
                .collect(Collectors.groupingBy(cat -> cat, Collectors.counting()));
    }

    public Stream<Double> mapToAmountsStream() {
        return transactions.stream()
                .map(Transaction::getAmount);
    }

    public void saveUsingJavaIo(String filename) {
        File file = new File(filename);
        try (FileWriter writer = new FileWriter(file, false)) {
            for (Transaction t : transactions) {
                writer.write(t.getTitle() + ";" + t.getAmount() + ";" + t.getCategory() + ";" + t.getDate() + "\n");
            }
            System.out.println("Zapisano dane przy użyciu java.io do pliku: " + filename);
        } catch (IOException e) {
            System.err.println("Błąd zapisu java.io: " + e.getMessage());
        }
    }

    public void readUsingJavaNio(String filename) {
        Path path = Paths.get(filename);
        try {
            System.out.println("\nOdczyt danych przy użyciu java.nio");
            List<String> lines = Files.readAllLines(path);
            lines.forEach(System.out::println);
        } catch (IOException e) {
            System.err.println("Błąd odczytu java.nio: " + e.getMessage());
        }
    }

    public void saveSortedAndFilteredTransactions(String filename, double minAmount) {
        Path path = Paths.get(filename);
        List<String> filteredAndSortedLines = transactions.stream()
                .filter(t -> t.getAmount() > minAmount)
                .sorted(Comparator.comparingDouble(Transaction::getAmount))
                .map(t -> t.getTitle() + " -> " + t.getAmount() + " PLN (" + t.getCategory() + ")")
                .collect(Collectors.toList());

        try {
            Files.write(path, filteredAndSortedLines);
            System.out.println("Zapisano odfiltrowane i posortowane dane do " + filename);
        } catch (IOException e) {
            System.err.println("Błąd zapisu java.nio: " + e.getMessage());
        }
    }
}