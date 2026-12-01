package com.finance.controller;

import com.finance.model.Account;
import com.finance.service.AccountService;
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

// Endpointy REST dla kont
@RestController
@RequestMapping("/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping
    public List<Account> getAll(
            @RequestParam(name = "includeInactive", defaultValue = "false") boolean includeInactive,
            @RequestParam(name = "currency", required = false) String currency) {
        if (currency != null && !currency.isBlank()) {
            return accountService.getAccountsByCurrency(currency);
        }
        return accountService.getAccounts(includeInactive);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Account> getById(@PathVariable("id") long id) {
        return accountService.getAccount(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Account> create(@RequestBody Account account) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(accountService.createAccount(account));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Account> update(
            @PathVariable("id") long id,
            @RequestBody Account account) {
        return accountService.updateAccount(id, account)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Soft delete ustawia isActive na false zamiast usuwać rekord z bazy
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> softDelete(@PathVariable("id") long id) {
        return accountService.softDeleteAccount(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}/permanent")
    public ResponseEntity<Void> hardDelete(@PathVariable("id") long id) {
        return accountService.deleteAccount(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}