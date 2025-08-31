package io.github.olgakolpakova.expensetracker.persistance.expense;

import io.github.olgakolpakova.expensetracker.persistance.account.Account;
import io.github.olgakolpakova.expensetracker.persistance.appuser.AppUser;
import io.github.olgakolpakova.expensetracker.persistance.expensecategory.ExpenseCategory;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "EXPENSE")
public class Expense {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID", nullable = false)
    private Integer id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "APP_USER_ID", nullable = false)
    private AppUser appUser;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ACCOUNT_ID", nullable = false)
    private Account account;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "EXPENSE_CATEGORY_ID", nullable = false)
    private ExpenseCategory expenseCategory;

    @NotNull
    @Column(name = "AMOUNT", nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @Column(name = "EXPENSE_DATE")
    private LocalDate expenseDate;

    @Size(max = 255)
    @Column(name = "COMMENT")
    private String comment;

}