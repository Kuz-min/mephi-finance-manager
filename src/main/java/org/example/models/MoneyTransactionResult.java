package org.example.models;

import java.util.List;

public record MoneyTransactionResult(
        MoneyTransaction transaction,
        MoneyCategory category,
        List<Warning> warnings) {
    public enum Warning {NegativeBalance, CategoryLimitReached}
}