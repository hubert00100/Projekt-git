package com.finance.service;

import com.finance.model.Transaction;
import com.finance.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;

    public TransactionService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @Transactional(readOnly = true)
    public List<Transaction> getTransactions(boolean includeInactive) {
        return includeInactive
                ? transactionRepository.findAll()
                : transactionRepository.findAllActive();
    }

    @Transactional(readOnly = true)
    public Optional<Transaction> getTransaction(long id) {
        return transactionRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public List<Transaction> getTransactionsByCategory(String category) {
        return transactionRepository.findByCategory(category);
    }

    @Transactional(readOnly = true)
    public double getActiveAmountSum() {
        return transactionRepository.sumActiveAmounts();
    }

    @Transactional
    public Transaction createTransaction(Transaction transaction) {
        Objects.requireNonNull(transaction, "Transaction must not be null");
        // Zerujemy id, aby JPA/baza wygenerowała nowy identyfikator
        transaction.setId(null);
        transaction.setActive(true);
        return transactionRepository.save(transaction);
    }

    @Transactional
    public Optional<Transaction> updateTransaction(long id, Transaction transaction) {
        Objects.requireNonNull(transaction, "Transaction must not be null");
        return transactionRepository.findById(id)
                .map(existing -> {
                    existing.setTitle(transaction.getTitle());
                    existing.setAmount(transaction.getAmount());
                    existing.setCategory(transaction.getCategory());
                    existing.setDate(transaction.getDate());
                    return transactionRepository.save(existing);
                });
    }

    @Transactional
    public boolean softDeleteTransaction(long id) {
        if (!transactionRepository.existsById(id)) {
            return false;
        }
        transactionRepository.softDeleteById(id);
        return true;
    }

    @Transactional
    public boolean deleteTransaction(long id) {
        if (!transactionRepository.existsById(id)) {
            return false;
        }
        transactionRepository.deleteById(id);
        return true;
    }
}