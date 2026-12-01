package com.finance.dto;

import com.finance.model.Transaction;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

import java.time.LocalDate;
import java.util.Objects;

@Getter
@AllArgsConstructor
@Builder
@ToString
public class TransactionDto {

    private final Long id;
    private final String title;
    private final double amount;
    private final String category;
    private final LocalDate date;

    // Tworzy migawkę stanu na podstawie encji transakcji
    public static TransactionDto fromEntity(Transaction entity) {
        Objects.requireNonNull(entity, "Transaction entity must not be null");
        return TransactionDto.builder()
                .id(entity.getId())
                .title(entity.getTitle())
                .amount(entity.getAmount())
                .category(entity.getCategory())
                .date(entity.getDate())
                .build();
    }

    // Przywraca zapisany stan do encji (np. przy wycofaniu zmian)
    public void restoreToEntity(Transaction entity) {
        Objects.requireNonNull(entity, "Transaction entity must not be null");
        entity.setId(this.id);
        entity.setTitle(this.title);
        entity.setAmount(this.amount);
        entity.setCategory(this.category);
        entity.setDate(this.date);
    }
}