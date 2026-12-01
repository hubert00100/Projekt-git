package com.finance.controller;

import com.finance.model.Transaction;
import com.finance.service.TransactionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

// Endpointy REST dla transakcji
@RestController
@RequestMapping("/transactions")
public class TransactionController {

    private static final String ACTIVE_AMOUNT_SUM_KEY = "activeAmountSum";

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @GetMapping
    public List<Transaction> getAll(
            @RequestParam(name = "includeInactive", defaultValue = "false") boolean includeInactive,
            @RequestParam(name = "category", required = false) String category) {
        if (category != null && !category.isBlank()) {
            return transactionService.getTransactionsByCategory(category);
        }
        return transactionService.getTransactions(includeInactive);
    }

    @GetMapping("/sum")
    public Map<String, Double> sumActive() {
        return Map.of(ACTIVE_AMOUNT_SUM_KEY, transactionService.getActiveAmountSum());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Transaction> getById(@PathVariable("id") long id) {
        return transactionService.getTransaction(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Transaction> create(@RequestBody Transaction transaction) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(transactionService.createTransaction(transaction));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Transaction> update(
            @PathVariable("id") long id,
            @RequestBody Transaction transaction) {
        return transactionService.updateTransaction(id, transaction)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> softDelete(@PathVariable("id") long id) {
        return transactionService.softDeleteTransaction(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}/permanent")
    public ResponseEntity<Void> hardDelete(@PathVariable("id") long id) {
        return transactionService.deleteTransaction(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}