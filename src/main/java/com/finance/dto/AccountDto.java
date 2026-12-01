package com.finance.dto;

import com.finance.model.Account;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

import java.util.Objects;

@Getter
@AllArgsConstructor
@Builder
@ToString
public class AccountDto {

    private final Long id;
    private final String accountNumber;
    private final String ownerName;
    private final double balance;
    private final String currency;

    // Tworzy migawkę stanu na podstawie encji konta
    public static AccountDto fromEntity(Account entity) {
        Objects.requireNonNull(entity, "Account entity must not be null");
        return AccountDto.builder()
                .id(entity.getId())
                .accountNumber(entity.getAccountNumber())
                .ownerName(entity.getOwnerName())
                .balance(entity.getBalance())
                .currency(entity.getCurrency())
                .build();
    }

    // Przywraca zapisany stan do encji (np. przy wycofaniu zmian)
    public void restoreToEntity(Account entity) {
        Objects.requireNonNull(entity, "Account entity must not be null");
        entity.setId(this.id);
        entity.setAccountNumber(this.accountNumber);
        entity.setOwnerName(this.ownerName);
        entity.setBalance(this.balance);
        entity.setCurrency(this.currency);
    }
}