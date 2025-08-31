package io.github.olgakolpakova.expensetracker.service.expense;

import io.github.olgakolpakova.expensetracker.controller.expense.dto.ExpenseCreateDto;
import io.github.olgakolpakova.expensetracker.controller.expense.dto.ExpenseSummary;
import io.github.olgakolpakova.expensetracker.controller.expense.dto.ExpenseUpdateDto;
import io.github.olgakolpakova.expensetracker.infrastructure.rest.exception.DataNotFoundException;
import io.github.olgakolpakova.expensetracker.infrastructure.rest.exception.ForbiddenException;
import io.github.olgakolpakova.expensetracker.infrastructure.rest.exception.UnprocessableEntityException;
import io.github.olgakolpakova.expensetracker.persistance.account.Account;
import io.github.olgakolpakova.expensetracker.persistance.account.AccountRepository;
import io.github.olgakolpakova.expensetracker.persistance.appuser.AppUser;
import io.github.olgakolpakova.expensetracker.persistance.appuser.AppUserRepository;
import io.github.olgakolpakova.expensetracker.persistance.expense.Expense;
import io.github.olgakolpakova.expensetracker.persistance.expense.ExpenseMapper;
import io.github.olgakolpakova.expensetracker.persistance.expense.ExpenseRepository;
import io.github.olgakolpakova.expensetracker.persistance.expensecategory.ExpenseCategory;
import io.github.olgakolpakova.expensetracker.persistance.expensecategory.ExpenseCategoryRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

import static io.github.olgakolpakova.expensetracker.infrastructure.rest.error.Error.*;

@Service
@RequiredArgsConstructor
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final AppUserRepository appUserRepository;
    private final AccountRepository accountRepository;
    private final ExpenseCategoryRepository expenseCategoryRepository;
    private final ExpenseMapper expenseMapper;

    @Transactional
    public void addExpense(ExpenseCreateDto dto) {
        Expense expense = createExpenseFrom(dto);
        updateAccountBalance(dto.getAccountId(), dto.getExpenseAmount().negate());
        expenseRepository.save(expense);
    }

    public ExpenseSummary getExpenseById(Integer expenseId) {
        Expense expense = getValidExpense(expenseId);
        return expenseMapper.toExpenseSummary(expense);
    }

    public List<ExpenseSummary> getAllExpenses() {
        List<Expense> expenses = expenseRepository.findAll();
        return expenseMapper.toExpenseSummaries(expenses);
    }

    @Transactional
    public void updateExpense(Integer expenseId, ExpenseUpdateDto dto) {
        Expense oldExpense = getValidExpense(expenseId);
        BigDecimal oldExpenseAmount = oldExpense.getAmount();
        Expense updatedExpense = createUpdatedExpenseFrom(oldExpense, dto);
        updateAccountBalance(updatedExpense.getAccount().getId(), updatedExpense.getAmount(), oldExpenseAmount);
        expenseRepository.save(updatedExpense);
    }

    @Transactional
    public void deleteExpenseBy(Integer expenseId) {
        Expense expense = getValidExpense(expenseId);
        updateAccountBalance(expense.getAccount().getId(), expense.getAmount());
        expenseRepository.delete(expense);
    }

    private Expense createExpenseFrom(ExpenseCreateDto dto) {
        AppUser appUser = getValidAppUser(dto.getAppUserId());
        Account account = getValidAccount(dto.getAccountId());
        ExpenseCategory expenseCategory = getValidExpenseCategory(dto.getExpenseCategoryId());

        validateAccountOwnership(appUser, account);
        validateSufficientFunds(account, dto.getExpenseAmount());

        Expense expense = expenseMapper.toExpense(dto);
        expense.setAppUser(appUser);
        expense.setAccount(account);
        expense.setExpenseCategory(expenseCategory);

        return expense;
    }

    private Expense createUpdatedExpenseFrom(Expense expense, ExpenseUpdateDto dto) {
        if (dto.getExpenseCategoryId() != null) {
            getValidExpenseCategory(dto.getExpenseCategoryId());
        }
        if (dto.getExpenseAmount() != null) {
            validateSufficientFunds(expense.getAccount(), dto.getExpenseAmount(), expense.getAmount());
        }
        expenseMapper.updateExpense(dto, expense);
        handleExpenseCategoryUpdate(dto, expense);
        return expense;
    }

    private AppUser getValidAppUser(Integer appUserId) {
        return appUserRepository.findById(appUserId)
                .orElseThrow(() -> new DataNotFoundException(APP_USER_NOT_FOUND.getMessage()));
    }

    private Account getValidAccount(Integer accountId) {
        return accountRepository.findById(accountId)
                .orElseThrow(() -> new DataNotFoundException(ACCOUNT_NOT_FOUND.getMessage()));
    }

    private ExpenseCategory getValidExpenseCategory(Integer expenseCategoryId) {
        return expenseCategoryRepository.findById(expenseCategoryId)
                .orElseThrow(() -> new DataNotFoundException(EXPENSE_CATEGORY_NOT_FOUND.getMessage()));
    }

    private Expense getValidExpense(Integer expenseId) {
        return expenseRepository.findById(expenseId)
                .orElseThrow(() -> new DataNotFoundException(EXPENSE_NOT_FOUND.getMessage()));
    }

    private void validateSufficientFunds(Account account, BigDecimal expenseAmount) {
        if (notEnoughBalance(account.getAmount(), expenseAmount)) {
            throw new UnprocessableEntityException(EXPENSE_AMOUNT_EXCEEDS_AVAILABLE_BALANCE.getMessage());
        }
    }

    private static boolean notEnoughBalance(BigDecimal availableBalance, BigDecimal expenseAmount) {
        return expenseAmount.compareTo(availableBalance) > 0;
    }

    private void validateSufficientFunds(Account account, BigDecimal newExpenseAmount, BigDecimal oldExpenseAmount) {
        if (expenseIncreased(newExpenseAmount, oldExpenseAmount) && notEnoughBalance(newExpenseAmount, oldExpenseAmount, account.getAmount())) {
            throw new UnprocessableEntityException(EXPENSE_AMOUNT_EXCEEDS_AVAILABLE_BALANCE.getMessage());
        }
    }

    private boolean expenseIncreased(BigDecimal newExpenseAmount, BigDecimal oldExpenseAmount) {
        BigDecimal delta = newExpenseAmount.subtract(oldExpenseAmount);
        return delta.compareTo(BigDecimal.ZERO) > 0;
    }

    private boolean notEnoughBalance(BigDecimal newExpenseAmount, BigDecimal oldExpenseAmount, BigDecimal availableBalance) {
        BigDecimal delta = newExpenseAmount.subtract(oldExpenseAmount);
        return delta.compareTo(availableBalance) > 0;
    }

    private void validateAccountOwnership(AppUser appUser, Account account) {
        if (!appUser.equals(account.getAppUser())) {
            throw new ForbiddenException(ACCOUNT_AND_USER_MISMATCH.getMessage());
        }
    }

    private void handleExpenseCategoryUpdate(ExpenseUpdateDto expenseUpdateDto, Expense expense) {
        if (isExpenseCategoryChanged(expenseUpdateDto, expense)) {
            ExpenseCategory expenseCategory = expenseCategoryRepository.getReferenceById(expenseUpdateDto.getExpenseCategoryId());
            expense.setExpenseCategory(expenseCategory);
        }
    }

    private static boolean isExpenseCategoryChanged(ExpenseUpdateDto expenseUpdateDto, Expense expense) {
        return expenseUpdateDto.getExpenseCategoryId() != null && !expenseUpdateDto.getExpenseCategoryId().equals(expense.getExpenseCategory().getId());
    }

    private void updateAccountBalance(Integer accountId, BigDecimal expenseAmount) {
        Account account = accountRepository.getReferenceById(accountId);
        account.setAmount(account.getAmount().add(expenseAmount));
        accountRepository.save(account);
    }

    private void updateAccountBalance(Integer accountId, BigDecimal newExpenseAmount, BigDecimal existingExpenseAmount) {
        if (!newExpenseAmount.equals(existingExpenseAmount)) {
            BigDecimal delta = newExpenseAmount.subtract(existingExpenseAmount);
            updateAccountBalance(accountId, delta.negate());
        }
    }

}

