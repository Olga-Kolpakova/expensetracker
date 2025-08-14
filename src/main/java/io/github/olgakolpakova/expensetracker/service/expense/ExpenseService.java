package io.github.olgakolpakova.expensetracker.service.expense;

import io.github.olgakolpakova.expensetracker.controller.expense.dto.ExpenseSummary;
import io.github.olgakolpakova.expensetracker.infrastructure.rest.exception.DataNotFoundException;
import io.github.olgakolpakova.expensetracker.persistance.expense.Expense;
import io.github.olgakolpakova.expensetracker.persistance.expense.ExpenseMapper;
import io.github.olgakolpakova.expensetracker.persistance.expense.ExpenseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

import static io.github.olgakolpakova.expensetracker.infrastructure.rest.error.Error.EXPENSE_NOT_FOUND;

@Service
@RequiredArgsConstructor
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final ExpenseMapper expenseMapper;

    public ExpenseSummary getExpenseById(Integer expenseId) {
        Expense expense = expenseRepository.findById(expenseId)
                .orElseThrow(() -> new DataNotFoundException(EXPENSE_NOT_FOUND.getMessage()));
        return expenseMapper.toExpenseSummary(expense);
    }

    public List<ExpenseSummary> getAllExpenses() {
        List<Expense> expenses = expenseRepository.findAll();
        return expenseMapper.toExpenseSummaries(expenses);
    }
}
