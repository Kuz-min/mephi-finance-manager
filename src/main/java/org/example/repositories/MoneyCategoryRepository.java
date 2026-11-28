package org.example.repositories;

import org.example.models.MoneyCategory;

import java.util.Collection;

public interface MoneyCategoryRepository {
    Collection<MoneyCategory> getAllMoneyCategories();

    void add(MoneyCategory category);
}
