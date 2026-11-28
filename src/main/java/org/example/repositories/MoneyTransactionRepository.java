package org.example.repositories;

import org.example.models.MoneyTransaction;

import java.util.Collection;

public interface MoneyTransactionRepository {
    Collection<MoneyTransaction> getAllMoneyTransactions();

    void add(MoneyTransaction transaction);
}
