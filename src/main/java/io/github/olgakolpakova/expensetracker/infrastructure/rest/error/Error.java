package io.github.olgakolpakova.expensetracker.infrastructure.rest.error;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum Error {

    EXPENSE_NOT_FOUND("Expense not found"),
    EXPENSE_AMOUNT_IS_GREATER_THAN_REMAINING_BALANCE("Expense amount is greater than remaining balance");

    private final String message;
}
