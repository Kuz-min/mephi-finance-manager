package org.example.repositories;

import com.google.gson.Gson;
import org.example.models.*;
import org.example.utilities.JsonConverter;

import java.io.*;
import java.util.*;

public final class AppRepository implements
        MoneyCategoryRepository,
        MoneyLimitRepository,
        MoneyTransactionRepository,
        UserRepository,
        UserWalletRepository {
    private static final Gson json = JsonConverter.create();

    private final HashMap<UUID, User> users;
    private final HashMap<UUID, UserWallet> wallets;
    private final HashMap<UUID, MoneyCategory> categories;
    private final HashMap<UUID, MoneyLimit> limits;
    private final HashMap<UUID, MoneyTransaction> transactions;

    private AppRepository() {
        this(
                new HashMap<UUID, User>(),
                new HashMap<UUID, UserWallet>(),
                new HashMap<UUID, MoneyCategory>(),
                new HashMap<UUID, MoneyLimit>(),
                new HashMap<UUID, MoneyTransaction>());
    }

    private AppRepository(
            HashMap<UUID, User> users,
            HashMap<UUID, UserWallet> wallets,
            HashMap<UUID, MoneyCategory> categories,
            HashMap<UUID, MoneyLimit> limits,
            HashMap<UUID, MoneyTransaction> transactions) {
        this.users = users;
        this.wallets = wallets;
        this.categories = categories;
        this.limits = limits;
        this.transactions = transactions;
    }

    @Override
    public Collection<MoneyCategory> getAllMoneyCategories() {
        return Collections.unmodifiableCollection(categories.values());
    }

    @Override
    public void add(MoneyCategory category) {
        categories.put(category.getId(), category);
    }

    @Override
    public Collection<MoneyLimit> getAllMoneyLimits() {
        return Collections.unmodifiableCollection(limits.values());
    }

    @Override
    public void add(MoneyLimit limit) {
        limits.put(limit.getId(), limit);
    }

    @Override
    public void remove(MoneyLimit limit) {
        limits.remove(limit.getId());
    }

    @Override
    public Collection<MoneyTransaction> getAllMoneyTransactions() {
        return Collections.unmodifiableCollection(transactions.values());
    }

    @Override
    public void add(MoneyTransaction transaction) {
        transactions.put(transaction.getId(), transaction);
    }

    @Override
    public Collection<User> getAllUsers() {
        return Collections.unmodifiableCollection(users.values());
    }

    @Override
    public void add(User user) {
        users.put(user.getId(), user);
    }

    @Override
    public UserWallet getUserWalletByUUID(UUID id) {
        return wallets.get(id);
    }

    @Override
    public Collection<UserWallet> getAllUserWallets() {
        return Collections.unmodifiableCollection(wallets.values());
    }

    @Override
    public void add(UserWallet wallet) {
        wallets.put(wallet.getId(), wallet);
    }

    public void save(String path) {
        try (Writer writer = new FileWriter(path)) {
            json.toJson(this, writer);
        } catch (IOException e) {
            throw new RuntimeException("Не удалось сохранить репозиторий в " + path, e);
        }
    }

    public static AppRepository load(String path) {
        var file = new File(path);

        if (!file.exists()) {
            return new AppRepository();
        }

        try (Reader reader = new FileReader(file)) {
            AppRepository repo = json.fromJson(reader, AppRepository.class);
            if (repo == null) {
                throw new RuntimeException("Файл " + path + " пуст или имеет неверный формат");
            }
            return repo;
        } catch (IOException e) {
            throw new RuntimeException("Не удалось загрузить репозиторий из " + path, e);
        }
    }
}
