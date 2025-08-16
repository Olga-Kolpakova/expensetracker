package io.github.olgakolpakova.expensetracker.persistance.expense;

import io.github.olgakolpakova.expensetracker.controller.expense.dto.ExpenseDto;
import io.github.olgakolpakova.expensetracker.controller.expense.dto.ExpenseSummary;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface ExpenseMapper {

    @Mapping(source = "appUser.name", target = "appUserName")
    @Mapping(source = "appUser.surname", target = "appUserSurname")
    @Mapping(source = "expenseCategory.name", target = "expenseCategoryName")
    @Mapping(source = "amount", target = "expenseAmount")
    @Mapping(source = "expenseDate", target = "expenseDate")
    @Mapping(source = "comment", target = "appUserComment")
    @Mapping(source = "account.amount", target = "remainingBalance")
    ExpenseSummary toExpenseSummary(Expense expense);

    List<ExpenseSummary> toExpenseSummaries(List<Expense> expenses);

    @Mapping(source = "expenseAmount", target = "amount")
    @Mapping(source = "expenseDate", target = "expenseDate")
    @Mapping(source = "comment", target = "comment")
    Expense toExpense(ExpenseDto expenseDto);
}
