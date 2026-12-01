package com.finance.repository;

import com.finance.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    @Query("SELECT t FROM Transaction t WHERE t.isActive = true ORDER BY t.id")
    List<Transaction> findAllActive();

    @Query("SELECT t FROM Transaction t WHERE t.category = :category ORDER BY t.date DESC")
    List<Transaction> findByCategory(@Param("category") String category);

    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t WHERE t.isActive = true")
    double sumActiveAmounts();

    // clearAutomatically czyści kontekst trwałości po zbiorczym UPDATE
    @Modifying(clearAutomatically = true)
    @Query("UPDATE Transaction t SET t.isActive = false WHERE t.id = :id")
    int softDeleteById(@Param("id") Long id);
}