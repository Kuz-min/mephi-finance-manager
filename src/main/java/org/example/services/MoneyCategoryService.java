package org.example.services;

import org.example.CurrentSessionAccessor;
import org.example.models.MoneyCategory;
import org.example.models.Wallet;
import org.example.repositories.MoneyCategoryRepository;

import java.util.List;
import java.util.Optional;

public final class MoneyCategoryService {
    private final CurrentSessionAccessor currentSessionAccessor;
    private final MoneyCategoryRepository repository;

    public MoneyCategoryService(CurrentSessionAccessor currentSessionAccessor, MoneyCategoryRepository repository) {
        this.currentSessionAccessor = currentSessionAccessor;
        this.repository = repository;
    }

    public MoneyCategory create(String name) {
        validateName(name);
        var wallet = requireCurrentWallet();

        if (findByName(wallet, name).isPresent()) {
            throw new IllegalArgumentException("Категория с именем " + name + " уже существует");
        }

        var category = new MoneyCategory(wallet.getId(), name);
        repository.add(category);
        return category;
    }

    public List<MoneyCategory> getAll() {
        var wallet = requireCurrentWallet();
        return repository.getAllMoneyCategories().stream()
                .filter(c -> c.getWalletId().equals(wallet.getId()))
                .toList();
    }

    public MoneyCategory getByName(String name) {
        validateName(name);
        var wallet = requireCurrentWallet();
        var category = findByName(wallet, name);
        if (category.isEmpty()) {
            throw new IllegalArgumentException("Категория не найдена " + name);
        }
        return category.get();
    }

    private Wallet requireCurrentWallet() {
        var wallet = currentSessionAccessor.getWallet();
        if (wallet == null) {
            throw new IllegalStateException("Кошелёк не инициализирован.");
        }
        return wallet;
    }

    private Optional<MoneyCategory> findByName(Wallet wallet, String name) {
        return repository.getAllMoneyCategories().stream()
                .filter(c -> c.getWalletId().equals(wallet.getId()) && c.getName().equals(name))
                .findFirst();
    }

    private static void validateName(String name) {
        if (name == null || name.isEmpty()) {
            throw new IllegalArgumentException("Название категории не может быть пустым");
        }
    }
}
