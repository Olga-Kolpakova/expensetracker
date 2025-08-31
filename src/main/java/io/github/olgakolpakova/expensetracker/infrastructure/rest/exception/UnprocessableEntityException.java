package io.github.olgakolpakova.expensetracker.infrastructure.rest.exception;

public class UnprocessableEntityException extends RuntimeException {
    public UnprocessableEntityException(String message) {
        super(message);
    }

}
