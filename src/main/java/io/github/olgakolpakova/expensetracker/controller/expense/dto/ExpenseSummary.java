package io.github.olgakolpakova.expensetracker.controller.expense.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ExpenseSummary implements Serializable {

    @NotNull
    private String appUserName;

    @NotNull
    private String appUserSurname;

    @NotNull
    private String expenseCategoryName;

    @NotNull
    private BigDecimal expenseAmount;

    private LocalDate expenseDate;

    @Size(max = 255)
    private String appUserComment;
}