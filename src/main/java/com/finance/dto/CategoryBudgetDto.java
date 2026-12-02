package com.finance.dto;

import com.finance.model.CategoryBudget;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

import java.util.Objects;

@Getter
@AllArgsConstructor
@Builder
@ToString
public class CategoryBudgetDto {

    private final Long id;
    private final String categoryName;
    private final double maxMonthlyLimit;
    private final double currentSpent;

    public static CategoryBudgetDto fromEntity(CategoryBudget entity) {
        Objects.requireNonNull(entity, "CategoryBudget entity must not be null");
        return CategoryBudgetDto.builder()
                .id(entity.getId())
                .categoryName(entity.getCategoryName())
                .maxMonthlyLimit(entity.getMaxMonthlyLimit())
                .currentSpent(entity.getCurrentSpent())
                .build();
    }

     public void restoreToEntity(CategoryBudget entity) {
        Objects.requireNonNull(entity, "CategoryBudget entity must not be null");
        entity.setId(this.id);
        entity.setCategoryName(this.categoryName);
        entity.setMaxMonthlyLimit(this.maxMonthlyLimit);
        entity.setCurrentSpent(this.currentSpent);
    }
}