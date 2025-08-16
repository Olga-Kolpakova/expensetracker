package io.github.olgakolpakova.expensetracker.infrastructure.rest.error;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum Error {

    APP_USER_NOT_FOUND("App user not found"),

    ACCOUNT_NOT_FOUND("Account not found"),
    ACCOUNT_AND_USER_MISMATCH("App user ID and account ID do not match"),

    EXPENSE_NOT_FOUND("Expense not found"),
    EXPENSE_CATEGORY_NOT_FOUND("Expense category not found"),
    EXPENSE_AMOUNT_EXCEEDS_AVAILABLE_BALANCE("Expense amount exceeds available balance");

    private final String message;
}
