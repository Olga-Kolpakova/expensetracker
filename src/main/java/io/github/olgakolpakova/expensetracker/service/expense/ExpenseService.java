package io.github.olgakolpakova.expensetracker.service.expense;

import io.github.olgakolpakova.expensetracker.controller.expense.dto.ExpenseDto;
import io.github.olgakolpakova.expensetracker.controller.expense.dto.ExpenseSummary;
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
    public void addExpense(ExpenseDto expenseDto) {
        validateExpenseDto(expenseDto);
        Expense expense = createExpense(expenseDto);
        decreaseAccountBalance(expenseDto.getAccountId(), expenseDto.getExpenseAmount());
        expenseRepository.save(expense);
    }

    public ExpenseSummary getExpenseById(Integer expenseId) {
        Expense expense = expenseRepository.findById(expenseId)
                .orElseThrow(() -> new DataNotFoundException(EXPENSE_NOT_FOUND.getMessage()));
        return expenseMapper.toExpenseSummary(expense);
    }

    public List<ExpenseSummary> getAllExpenses() {
        List<Expense> expenses = expenseRepository.findAll();
        return expenseMapper.toExpenseSummaries(expenses);
    }

    @Transactional
    public void deleteExpenseBy(Integer expenseId) {
        Expense expense = getValidExpense(expenseId);
        increaseAccountBalance(expense.getAccount().getId(), expense.getAmount());
        expenseRepository.delete(expense);
    }

    private Expense createExpense(ExpenseDto expenseDto) {
        Expense expense = expenseMapper.toExpense(expenseDto);

        addAppUserToExpense(expenseDto.getAppUserId(), expense);
        addAccountToExpense(expenseDto.getAccountId(), expense);
        addExpenseCategoryToExpense(expenseDto.getExpenseCategoryId(), expense);

        return expense;
    }

    private void validateExpenseDto(ExpenseDto expenseDto) {
        getValidAppUser(expenseDto.getAppUserId());
        getValidAccount(expenseDto.getAccountId());
        getValidExpenseCategory(expenseDto.getExpenseCategoryId());
        ensureAccountBelongsToAppUser(expenseDto.getAppUserId(), expenseDto.getAccountId());
        ensureSufficientBalance(expenseDto.getAccountId(), expenseDto.getExpenseAmount());
    }

    private void getValidAppUser(Integer appUserId) {
        appUserRepository.findById(appUserId)
                .orElseThrow(() -> new DataNotFoundException(APP_USER_NOT_FOUND.getMessage()));
    }

    private void getValidAccount(Integer accountId) {
        accountRepository.findById(accountId)
                .orElseThrow(() -> new DataNotFoundException(ACCOUNT_NOT_FOUND.getMessage()));
    }

    private void getValidExpenseCategory(Integer expenseCategoryId) {
        expenseCategoryRepository.findById(expenseCategoryId)
                .orElseThrow(() -> new DataNotFoundException(EXPENSE_CATEGORY_NOT_FOUND.getMessage()));
    }

    private void ensureSufficientBalance(Integer accountId, BigDecimal expenseAmount) {
        Account account = accountRepository.getReferenceById(accountId);
        if (expenseAmount.compareTo(account.getAmount()) > 0) {
            throw new UnprocessableEntityException(EXPENSE_AMOUNT_EXCEEDS_AVAILABLE_BALANCE.getMessage());
        }
    }

    private void ensureAccountBelongsToAppUser(Integer appUserId, Integer accountId) {
        AppUser appUser = appUserRepository.getReferenceById(appUserId);
        Account account = accountRepository.getReferenceById(accountId);
        if (!appUser.equals(account.getAppUser())) {
            throw new ForbiddenException(ACCOUNT_AND_USER_MISMATCH.getMessage());
        }
    }

    private void addAppUserToExpense(Integer appUserId, Expense expense) {
        AppUser appUser = appUserRepository.getReferenceById(appUserId);
        expense.setAppUser(appUser);
    }

    private void addAccountToExpense(Integer accountId, Expense expense) {
        Account account = accountRepository.getReferenceById(accountId);
        expense.setAccount(account);
    }

    private void addExpenseCategoryToExpense(Integer expenseCategoryId, Expense expense) {
        ExpenseCategory expenseCategory = expenseCategoryRepository.getReferenceById(expenseCategoryId);
        expense.setExpenseCategory(expenseCategory);
    }

    private void decreaseAccountBalance(Integer accountId, BigDecimal expenseAmount) {
        Account account = accountRepository.getReferenceById(accountId);
        account.setAmount(account.getAmount().subtract(expenseAmount));
        accountRepository.save(account);
    }

    private Expense getValidExpense(Integer expenseId) {
        return expenseRepository.findById(expenseId)
                .orElseThrow(() -> new DataNotFoundException(EXPENSE_NOT_FOUND.getMessage()));
    }

    private void increaseAccountBalance(Integer accountId, BigDecimal expenseAmount) {
        Account account = accountRepository.getReferenceById(accountId);
        account.setAmount(account.getAmount().add(expenseAmount));
        accountRepository.save(account);
    }
}

