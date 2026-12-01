package com.finance.repository;

import com.finance.model.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AccountRepository extends JpaRepository<Account, Long> {

    @Query("SELECT a FROM Account a WHERE a.isActive = true ORDER BY a.id")
    List<Account> findAllActive();

    @Query("SELECT a FROM Account a WHERE LOWER(a.currency) = LOWER(:currency) ORDER BY a.id")
    List<Account> findByCurrency(@Param("currency") String currency);

    // clearAutomatically czyści kontekst trwałości po zbiorczym UPDATE
    @Modifying(clearAutomatically = true)
    @Query("UPDATE Account a SET a.isActive = false WHERE a.id = :id")
    int softDeleteById(@Param("id") Long id);
}