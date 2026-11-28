package org.example.repositories;

import org.example.models.MoneyLimit;

import java.util.Collection;

public interface MoneyLimitRepository {
    Collection<MoneyLimit> getAllMoneyLimits();

    void add(MoneyLimit limit);

    void remove(MoneyLimit limit);
}
