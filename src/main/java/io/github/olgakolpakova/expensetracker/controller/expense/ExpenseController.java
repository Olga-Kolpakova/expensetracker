package io.github.olgakolpakova.expensetracker.controller.expense;

import io.github.olgakolpakova.expensetracker.controller.expense.dto.ExpenseDto;
import io.github.olgakolpakova.expensetracker.controller.expense.dto.ExpenseSummary;
import io.github.olgakolpakova.expensetracker.service.expense.ExpenseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class ExpenseController {

    private final ExpenseService expenseService;

    @PostMapping("/expense")
    @Operation(
            summary = "Adds a new expense to the database and updates the account balance",
            description = """
                    Creates a new expense in the database and decreases account balance by the sum of expense. Possible errors:
                    - 400 (BAD_REQUEST): request body fails validation (missing required field, invalid format, expense date in the future, etc.).
                    - 403 (FORBIDDEN): app user ID and account ID do not match.
                    - 404 (DATA_NOT_FOUND): app user ID, expense category ID, or account ID not found.
                    - 422 (UNPROCESSABLE_ENTITY): expense amount exceeds the available balance of the account.""")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "400", description = "Request body fails validation"),
            @ApiResponse(responseCode = "403", description = "App user ID and account ID do not match"),
            @ApiResponse(responseCode = "404", description = "App user, account, or expense category not found"),
            @ApiResponse(responseCode = "422", description = "Expense amount exceeds available balance")
    })
    public void addExpense(@RequestBody @Valid ExpenseDto expenseDto) {
        expenseService.addExpense(expenseDto);
    }

    @GetMapping("/expense/{expenseId}")
    @Operation(summary = "Finds an expense by its ID",
            description = "Finds an expense by its ID, if no match is found then an error with error code 404 (DATA_NOT_FOUND) is thrown.")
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

    @DeleteMapping("/expenses/{expenseId}")
    @Operation(summary = "Deletes an expense by ID and updates the account balance",
            description = "Removes an expense with the specified ID from the database and increases the related account balance by the expense amount. If the expense with the provided ID is not found, an error with the code 404 (DATA_NOT_FOUND) is returned.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "404", description = "Expense not found")})
    public void deleteExpense(@PathVariable Integer expenseId) {
        expenseService.deleteExpenseBy(expenseId);
    }
}
