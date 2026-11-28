package org.example.models;

import java.math.BigDecimal;
import java.util.UUID;

public final class MoneyLimit {
    private final UUID id;
    private final UUID categoryId;
    private final BigDecimal limit;

    public MoneyLimit(UUID categoryId, BigDecimal limit) {
        this(UUID.randomUUID(), categoryId, limit);
    }

    public MoneyLimit(UUID id, UUID categoryId, BigDecimal limit) {
        this.id = id;
        this.categoryId = categoryId;
        this.limit = limit;
    }

    public UUID getId() {
        return id;
    }

    public UUID getCategoryId() {
        return categoryId;
    }

    public BigDecimal getLimit() {
        return limit;
    }
}
