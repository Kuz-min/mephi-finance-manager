package org.example.services;

import org.example.CurrentSessionAccessor;
import org.example.models.MoneyCategory;
import org.example.models.MoneyTransaction;
import org.example.models.Wallet;
import org.example.repositories.MoneyTransactionRepository;

import java.math.BigDecimal;
import java.util.List;

public final class MoneyTransactionService {
    private final CurrentSessionAccessor currentSessionAccessor;
    private final MoneyTransactionRepository repository;

    public MoneyTransactionService(
            CurrentSessionAccessor currentSessionAccessor,
            MoneyTransactionRepository repository) {
        this.currentSessionAccessor = currentSessionAccessor;
        this.repository = repository;
    }

    public MoneyTransaction create(MoneyCategory category, BigDecimal amount) {
        validateAmount(amount);
        var wallet = requireCurrentWallet();
        var transaction = new MoneyTransaction(wallet.getId(), category.getId(), amount);
        repository.add(transaction);
        return transaction;
    }

    public List<MoneyTransaction> getAll() {
        return getAll(null);
    }

    public List<MoneyTransaction> getAll(List<MoneyCategory> categories) {
        var wallet = requireCurrentWallet();
        var transactions = repository.getAllMoneyTransactions().stream()
                .filter(t -> t.getWalletId().equals(wallet.getId()));

        if (categories != null && !categories.isEmpty()) {
            var categoryIds = categories.stream().map(MoneyCategory::getId).toList();
            transactions = transactions.filter(t -> categoryIds.contains(t.getCategoryId()));
        }

        return transactions.toList();
    }

    private Wallet requireCurrentWallet() {
        var wallet = currentSessionAccessor.getWallet();
        if (wallet == null) {
            throw new IllegalStateException("Кошелёк не инициализирован.");
        }
        return wallet;
    }

    private static void validateAmount(BigDecimal amount) {
        if (amount == null) {
            throw new IllegalArgumentException("Сумма транзакции не может быть null");
        }
        if (amount.signum() == 0) {
            throw new IllegalArgumentException("Сумма транзакции не может быть нулевой");
        }
    }
}