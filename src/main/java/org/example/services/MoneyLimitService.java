package org.example.services;

import org.example.CurrentSessionAccessor;
import org.example.models.MoneyCategory;
import org.example.models.MoneyLimit;
import org.example.repositories.MoneyLimitRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public final class MoneyLimitService {
    private final MoneyCategoryService moneyCategoryService;
    private final CurrentSessionAccessor currentSessionAccessor;
    private final MoneyLimitRepository repository;

    public MoneyLimitService(
            MoneyCategoryService moneyCategoryService,
            CurrentSessionAccessor currentSessionAccessor,
            MoneyLimitRepository repository) {
        this.moneyCategoryService = moneyCategoryService;
        this.currentSessionAccessor = currentSessionAccessor;
        this.repository = repository;
    }

    public MoneyLimit create(MoneyCategory category, BigDecimal amount) {
        validateCategory(category);
        validateAmount(amount);
        if (findByCategory(category).isPresent()) {
            throw new IllegalArgumentException("Для категории " + category.getName() + " уже задан лимит");
        }

        var limit = new MoneyLimit(category.getId(), amount);
        repository.add(limit);
        return limit;
    }

    public Optional<MoneyLimit> findByCategory(MoneyCategory category) {
        return repository.getAllMoneyLimits().stream()
                .filter(l -> l.getCategoryId().equals(category.getId()))
                .findFirst();
    }

    public List<MoneyLimit> getAll() {
        var categories = moneyCategoryService.getAll().stream().map(MoneyCategory::getId).toList();
        return repository.getAllMoneyLimits().stream()
                .filter(l -> categories.contains(l.getCategoryId()))
                .toList();
    }

    public void delete(MoneyCategory category) {
        validateCategory(category);

        var limit = findByCategory(category)
                .orElseThrow(() -> new IllegalArgumentException("Для категории " + category.getName() + " лимит не задан"));

        repository.remove(limit);
    }

    private void validateCategory(MoneyCategory category) {
        if (category == null) {
            throw new IllegalArgumentException("Категория не может быть null");
        }
        var wallet = currentSessionAccessor.getWallet();
        if (wallet == null) {
            throw new IllegalStateException("Кошелёк не инициализирован.");
        }
        if (!category.getWalletId().equals(wallet.getId())) {
            throw new IllegalArgumentException("Категория " + category.getName() + " не принадлежит текущему кошельку");
        }
    }

    private static void validateAmount(BigDecimal amount) {
        if (amount == null) {
            throw new IllegalArgumentException("Сумма лимита не может быть null");
        }
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("Сумма лимита должна быть положительной");
        }
    }
}
