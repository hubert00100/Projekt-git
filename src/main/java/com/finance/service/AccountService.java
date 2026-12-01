package com.finance.service;

import com.finance.model.Account;
import com.finance.repository.AccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class AccountService {

    private final AccountRepository accountRepository;

    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Transactional(readOnly = true)
    public List<Account> getAccounts(boolean includeInactive) {
        return includeInactive
                ? accountRepository.findAll()
                : accountRepository.findAllActive();
    }

    @Transactional(readOnly = true)
    public Optional<Account> getAccount(long id) {
        return accountRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public List<Account> getAccountsByCurrency(String currency) {
        return accountRepository.findByCurrency(currency);
    }

    @Transactional
    public Account createAccount(Account account) {
        Objects.requireNonNull(account, "Account must not be null");
        // Zerujemy id, aby baza/JPA wygenerowała nowy identyfikator
        account.setId(null);
        account.setActive(true);
        return accountRepository.save(account);
    }

    @Transactional
    public Optional<Account> updateAccount(long id, Account account) {
        Objects.requireNonNull(account, "Account must not be null");
        return accountRepository.findById(id)
                .map(existing -> {
                    existing.setAccountNumber(account.getAccountNumber());
                    existing.setOwnerName(account.getOwnerName());
                    existing.setBalance(account.getBalance());
                    existing.setCurrency(account.getCurrency());
                    return accountRepository.save(existing);
                });
    }

    @Transactional
    public boolean softDeleteAccount(long id) {
        if (!accountRepository.existsById(id)) {
            return false;
        }
        accountRepository.softDeleteById(id);
        return true;
    }

    @Transactional
    public boolean deleteAccount(long id) {
        if (!accountRepository.existsById(id)) {
            return false;
        }
        accountRepository.deleteById(id);
        return true;
    }
}