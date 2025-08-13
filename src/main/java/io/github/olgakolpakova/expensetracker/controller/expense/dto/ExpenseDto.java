package io.github.olgakolpakova.expensetracker.controller.expense.dto;

import io.github.olgakolpakova.expensetracker.persistance.expense.Expense;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO for {@link Expense}
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ExpenseDto implements Serializable {

    @NotNull
    private Integer appUserId;

    @NotNull
    private Integer accountId;

    @NotNull
    private Integer expenseCategoryId;

    @NotNull
    private BigDecimal expenseAmount;

    private LocalDate expenseDate;

    @Size(max = 255)
    private String comment;
}