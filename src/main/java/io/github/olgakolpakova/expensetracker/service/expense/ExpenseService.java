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
    public void addExpense(ExpenseCreateDto expenseCreateDto) {
        validateExpenseCreateDto(expenseCreateDto);
        Expense expense = createExpense(expenseCreateDto);
        decreaseAccountBalance(expenseCreateDto.getAccountId(), expenseCreateDto.getExpenseAmount());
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
    public void updateExpense(Integer expenseId, ExpenseUpdateDto expenseUpdateDto) {
        getValidExpense(expenseId);
        validateExpenseUpdateDto(expenseId, expenseUpdateDto);

        Expense oldExpense = expenseRepository.getReferenceById(expenseId);
        BigDecimal oldExpenseAmount = oldExpense.getAmount();

        Expense newExpense = getUpdatedExpense(expenseId, expenseUpdateDto);
        adjustAccountBalance(newExpense.getAccount().getId(), newExpense.getAmount(), oldExpenseAmount);
        expenseRepository.save(newExpense);
    }

    @Transactional
    public void deleteExpenseBy(Integer expenseId) {
        Expense expense = getValidExpense(expenseId);
        increaseAccountBalance(expense.getAccount().getId(), expense.getAmount());
        expenseRepository.delete(expense);
    }

    private Expense createExpense(ExpenseCreateDto expenseCreateDto) {
        Expense expense = expenseMapper.toExpense(expenseCreateDto);

        addAppUserToExpense(expenseCreateDto.getAppUserId(), expense);
        addAccountToExpense(expenseCreateDto.getAccountId(), expense);
        addExpenseCategoryToExpense(expenseCreateDto.getExpenseCategoryId(), expense);

        return expense;
    }

    private void validateExpenseCreateDto(ExpenseCreateDto expenseCreateDto) {
        getValidAppUser(expenseCreateDto.getAppUserId());
        getValidAccount(expenseCreateDto.getAccountId());
        getValidExpenseCategory(expenseCreateDto.getExpenseCategoryId());
        ensureAccountBelongsToAppUser(expenseCreateDto.getAppUserId(), expenseCreateDto.getAccountId());
        ensureSufficientBalanceForCreate(expenseCreateDto.getAccountId(), expenseCreateDto.getExpenseAmount());
    }


    private void validateExpenseUpdateDto(Integer expenseId, ExpenseUpdateDto expenseUpdateDto) {
        getValidExpenseCategory(expenseUpdateDto.getExpenseCategoryId());
        Expense existingExpense = expenseRepository.getReferenceById(expenseId);
        ensureSufficientBalanceForUpdate(existingExpense.getAccount().getId(), expenseUpdateDto.getAmount(), existingExpense.getAmount());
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

    private Expense getValidExpense(Integer expenseId) {
        return expenseRepository.findById(expenseId)
                .orElseThrow(() -> new DataNotFoundException(EXPENSE_NOT_FOUND.getMessage()));
    }

    private void ensureSufficientBalanceForCreate(Integer accountId, BigDecimal expenseAmount) {
        Account account = accountRepository.getReferenceById(accountId);
        if (expenseAmount.compareTo(account.getAmount()) > 0) {
            throw new UnprocessableEntityException(EXPENSE_AMOUNT_EXCEEDS_AVAILABLE_BALANCE.getMessage());
        }
    }

    private void ensureSufficientBalanceForUpdate(Integer accountId, BigDecimal newExpenseAmount, BigDecimal existingExpenseAmount) {
        Account account = accountRepository.getReferenceById(accountId);
        if (expenseIncreased(newExpenseAmount, existingExpenseAmount) && notEnoughBalance(newExpenseAmount, existingExpenseAmount, account.getAmount())) {
            throw new UnprocessableEntityException(EXPENSE_AMOUNT_EXCEEDS_AVAILABLE_BALANCE.getMessage());
        }
    }

    private boolean expenseIncreased(BigDecimal newExpenseAmount, BigDecimal existingExpenseAmount) {
        BigDecimal delta = newExpenseAmount.subtract(existingExpenseAmount);
        return delta.compareTo(BigDecimal.ZERO) > 0;
    }

    private boolean notEnoughBalance(BigDecimal newExpenseAmount, BigDecimal existingExpenseAmount, BigDecimal availableBalance) {
        BigDecimal delta = newExpenseAmount.subtract(existingExpenseAmount);
        return delta.compareTo(availableBalance) > 0;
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

    private Expense getUpdatedExpense(Integer expenseId, ExpenseUpdateDto expenseUpdateDto) {
        Expense expense = expenseRepository.getReferenceById(expenseId);
        expenseMapper.updateExpense(expenseUpdateDto, expense);
        handleExpenseCategoryUpdate(expenseUpdateDto, expense);
        return expense;
    }

    private void handleExpenseCategoryUpdate(ExpenseUpdateDto expenseUpdateDto, Expense expense) {
        if (isExpenseCategoryChanged(expenseUpdateDto, expense)) {
            ExpenseCategory expenseCategory = expenseCategoryRepository.getReferenceById(expenseUpdateDto.getExpenseCategoryId());
            expense.setExpenseCategory(expenseCategory);
        }
    }

    private static boolean isExpenseCategoryChanged(ExpenseUpdateDto expenseUpdateDto, Expense expense) {
        return !expenseUpdateDto.getExpenseCategoryId().equals(expense.getExpenseCategory().getId());
    }

    private void decreaseAccountBalance(Integer accountId, BigDecimal expenseAmount) {
        Account account = accountRepository.getReferenceById(accountId);
        account.setAmount(account.getAmount().subtract(expenseAmount));
        accountRepository.save(account);
    }

    private void increaseAccountBalance(Integer accountId, BigDecimal expenseAmount) {
        Account account = accountRepository.getReferenceById(accountId);
        account.setAmount(account.getAmount().add(expenseAmount));
        accountRepository.save(account);
    }

    private void adjustAccountBalance(Integer accountId, BigDecimal newExpenseAmount, BigDecimal existingExpenseAmount) {
        if (!newExpenseAmount.equals(existingExpenseAmount)) {
            BigDecimal delta = newExpenseAmount.subtract(existingExpenseAmount);
            if (delta.compareTo(BigDecimal.ZERO) > 0) {
                decreaseAccountBalance(accountId, delta);
            } else {
                increaseAccountBalance(accountId, delta.abs());
            }
        }
    }
}

