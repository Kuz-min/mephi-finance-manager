package org.example.models;

import java.math.BigDecimal;
import java.util.UUID;

public final class UserWallet implements Wallet {
    private final UUID id;
    private final UUID userId;
    private BigDecimal balance;

    public UserWallet(UUID userId) {
        this(UUID.randomUUID(), userId, BigDecimal.ZERO);
    }

    public UserWallet(UUID id, UUID userId, BigDecimal balance) {
        this.id = id;
        this.userId = userId;
        this.balance = balance;
    }

    public UUID getId() {
        return id;
    }

    public UUID getUserId() {
        return userId;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void apply(MoneyTransaction transaction) {
        if (!transaction.getWalletId().equals(id)) {
            throw new IllegalArgumentException("Транзакция " + transaction.getId() + " не может быть применена к кошельку " + id);
        }
        balance = balance.add(transaction.getAmount());
    }
}
