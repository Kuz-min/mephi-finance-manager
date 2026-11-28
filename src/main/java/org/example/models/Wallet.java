package org.example.models;

import java.math.BigDecimal;
import java.util.UUID;

public interface Wallet {
    UUID getId();

    UUID getUserId();

    BigDecimal getBalance();
}
