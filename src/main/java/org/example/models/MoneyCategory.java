package org.example.models;

import java.util.UUID;

public final class MoneyCategory {
    private final UUID id;
    private final UUID walletId;
    private final String name;

    public MoneyCategory(UUID walletId, String name) {
        this(UUID.randomUUID(), walletId, name);
    }

    public MoneyCategory(UUID id, UUID walletId, String name) {
        this.id = id;
        this.walletId = walletId;
        this.name = name;
    }

    public UUID getId() {
        return id;
    }

    public UUID getWalletId() {
        return walletId;
    }

    public String getName() {
        return name;
    }
}
