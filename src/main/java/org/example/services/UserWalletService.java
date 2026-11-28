package org.example.services;

import org.example.CurrentSessionAccessor;
import org.example.models.MoneyTransaction;
import org.example.models.User;
import org.example.models.UserWallet;
import org.example.repositories.UserWalletRepository;

import java.util.Optional;

public final class UserWalletService {
    private final CurrentSessionAccessor currentSessionAccessor;
    private final UserWalletRepository repository;

    public UserWalletService(CurrentSessionAccessor currentSessionAccessor, UserWalletRepository repository) {
        this.currentSessionAccessor = currentSessionAccessor;
        this.repository = repository;
    }

    public void setup() {
        var user = currentSessionAccessor.getUser();
        if (user == null) {
            throw new IllegalStateException("Пользователь не авторизован");
        }

        var wallet = findByUser(user).orElseGet(() -> create(user));
        currentSessionAccessor.set(wallet);
    }

    public void apply(MoneyTransaction transaction) {
        var wallet = repository.getUserWalletByUUID(transaction.getWalletId());
        if (wallet == null) {
            throw new IllegalStateException("Кошелёк не найдена " + transaction.getWalletId());
        }
        wallet.apply(transaction);
    }

    private Optional<UserWallet> findByUser(User user) {
        return repository.getAllUserWallets().stream()
                .filter(w -> w.getUserId().equals(user.getId()))
                .findFirst();
    }

    private UserWallet create(User user) {
        var wallet = new UserWallet(user.getId());
        repository.add(wallet);
        return wallet;
    }
}
