package io.github.olgakolpakova.expensetracker.controller.expense;

import io.github.olgakolpakova.expensetracker.controller.expense.dto.ExpenseSummary;
import io.github.olgakolpakova.expensetracker.service.expense.ExpenseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class ExpenseController {

    private final ExpenseService expenseService;

    @GetMapping("/expense/{expenseId}")
    @Operation(summary = "Finds an expense by its ID",
            description = "Finds an expense by its ID, if no match is found then an error with error code 404 is thrown.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "404", description = "Expense not found")
    })
    public ExpenseSummary getExpenseById(@PathVariable Integer expenseId) {
        return expenseService.getExpenseById(expenseId);
    }

    @GetMapping("/expenses")
    @Operation(summary = "Returns a list of all expenses",
            description = "If there are no expenses, returns an empty array")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "OK")})
    public List<ExpenseSummary> getAllExpenses() {
        return expenseService.getAllExpenses();
    }
}
