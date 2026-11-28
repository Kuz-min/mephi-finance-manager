package org.example.models;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public final class MoneyTransaction {
    private final UUID id;
    private final UUID walletId;
    private final UUID categoryId;
    private final BigDecimal amount;
    private final Instant timestamp;

    public MoneyTransaction(UUID walletId, UUID categoryId, BigDecimal amount) {
        this(UUID.randomUUID(), walletId, categoryId, amount, Instant.now());
    }

    public MoneyTransaction(UUID id, UUID walletId, UUID categoryId, BigDecimal amount, Instant timestamp) {
        this.id = id;
        this.walletId = walletId;
        this.categoryId = categoryId;
        this.amount = amount;
        this.timestamp = timestamp;
    }

    public UUID getId() {
        return id;
    }

    public UUID getWalletId() {
        return walletId;
    }

    public UUID getCategoryId() {
        return categoryId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public Instant getTimestamp() {
        return timestamp;
    }
}
