package io.github.olgakolpakova.expensetracker.controller.expense.dto;

import io.github.olgakolpakova.expensetracker.persistance.expense.Expense;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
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
public class ExpenseCreateDto implements Serializable {

    @NotNull(message = "App user ID must be provided")
    @Positive(message = "App user ID must be a positive number")
    private Integer appUserId;

    @NotNull(message = "Account ID must be provided")
    @Positive(message = "Account ID must be a positive number")
    private Integer accountId;

    @NotNull(message = "Expense category ID must be provided")
    @Positive(message = "Expense category ID must be a positive number")
    private Integer expenseCategoryId;

    @NotNull(message = "Expense amount must be provided")
    @Positive(message = "Expense amount must be a positive number")
    private BigDecimal expenseAmount;

    @PastOrPresent(message = "Expense date must be in the past or present")
    private LocalDate expenseDate;

    @Size(max = 255, message = "Comment must not exceed 255 characters")
    private String comment;
}