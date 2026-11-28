package org.example.services;

import org.example.CurrentSessionAccessor;
import org.example.models.*;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

public final class FinanceService {
    private final UserWalletService userWalletService;
    private final MoneyTransactionService moneyTransactionService;
    private final MoneyCategoryService moneyCategoryService;
    private final MoneyLimitService moneyLimitService;
    private final CurrentSessionAccessor currentSessionAccessor;

    public FinanceService(
            UserWalletService userWalletService,
            MoneyTransactionService moneyTransactionService,
            MoneyCategoryService moneyCategoryService,
            MoneyLimitService moneyLimitService,
            CurrentSessionAccessor currentSessionAccessor) {
        this.userWalletService = userWalletService;
        this.moneyTransactionService = moneyTransactionService;
        this.moneyCategoryService = moneyCategoryService;
        this.moneyLimitService = moneyLimitService;
        this.currentSessionAccessor = currentSessionAccessor;
    }

    public MoneyTransactionResult createIncome(MoneyCategory category, BigDecimal amount) {
        requireCurrentWallet();

        var transaction = moneyTransactionService.create(category, amount);
        userWalletService.apply(transaction);

        return new MoneyTransactionResult(transaction, category, Collections.emptyList());
    }

    public MoneyTransactionResult createExpense(MoneyCategory category, BigDecimal amount) {
        var wallet = requireCurrentWallet();

        var transaction = moneyTransactionService.create(category, amount.negate());
        userWalletService.apply(transaction);

        var warnings = new ArrayList<MoneyTransactionResult.Warning>();
        if (wallet.getBalance().signum() < 0) {
            warnings.add(MoneyTransactionResult.Warning.NegativeBalance);
        }
        if (isCategoryLimitReached(category)) {
            warnings.add(MoneyTransactionResult.Warning.CategoryLimitReached);
        }

        return new MoneyTransactionResult(transaction, category, warnings);
    }

    public FinanceReport createReport() {
        return createReport(null);
    }

    public FinanceReport createReport(List<MoneyCategory> categories) {
        requireCurrentWallet();

        var transactions = moneyTransactionService.getAll(categories);

        var income = BigDecimal.ZERO;
        var expense = BigDecimal.ZERO;
        var incomeByCategory = new HashMap<UUID, BigDecimal>();
        var expenseByCategory = new HashMap<UUID, BigDecimal>();

        for (var transaction : transactions) {
            var amount = transaction.getAmount();
            var categoryId = transaction.getCategoryId();
            if (amount.signum() > 0) {
                income = income.add(amount);
                incomeByCategory.merge(categoryId, amount, BigDecimal::add);
            } else if (amount.signum() < 0) {
                var absolute = amount.negate();
                expense = expense.add(absolute);
                expenseByCategory.merge(categoryId, absolute, BigDecimal::add);
            }
        }

        var limits = moneyLimitService.getAll().stream()
                .collect(Collectors.toMap(MoneyLimit::getCategoryId, MoneyLimit::getLimit));

        var categoriesToReport = categories != null && !categories.isEmpty()
                ? categories
                : moneyCategoryService.getAll();

        var incomes = new ArrayList<FinanceReport.CategoryReport>();
        var expenses = new ArrayList<FinanceReport.CategoryReport>();

        for (var category : categoriesToReport) {
            var categoryIncome = incomeByCategory.get(category.getId());
            if (categoryIncome != null && categoryIncome.signum() > 0) {
                incomes.add(new FinanceReport.CategoryReport(
                        category.getName(),
                        categoryIncome,
                        null));
            }

            var categoryExpense = expenseByCategory.get(category.getId());
            if (categoryExpense != null && categoryExpense.signum() > 0) {
                expenses.add(new FinanceReport.CategoryReport(
                        category.getName(),
                        categoryExpense,
                        limits.get(category.getId())));
            }
        }

        return new FinanceReport(income, expense, incomes, expenses);
    }

    private Wallet requireCurrentWallet() {
        var wallet = currentSessionAccessor.getWallet();
        if (wallet == null) {
            throw new IllegalStateException("Кошелёк не инициализирован.");
        }
        return wallet;
    }

    private boolean isCategoryLimitReached(MoneyCategory category) {
        var limit = moneyLimitService.findByCategory(category);
        if (limit.isEmpty()) {
            return false;
        }

        var transactions = moneyTransactionService.getAll(List.of(category));

        var balance = transactions.stream()
                .map(MoneyTransaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return limit.get().getLimit().add(balance).signum() <= 0;
    }
}
