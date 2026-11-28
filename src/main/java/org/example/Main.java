package org.example;

import org.example.models.MoneyCategory;
import org.example.models.MoneyTransactionResult;
import org.example.repositories.AppRepository;
import org.example.services.*;

import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.function.Consumer;
import java.util.stream.Collectors;

public final class Main {
    static void main(String[] args) {
        new ConsoleApp().run();
    }
}

final class ConsoleApp {
    private static final String DATA_PATH = "data.json";

    private record Command(
            String name,
            String usage,
            String description,
            Consumer<String[]> action) {
    }

    private final Scanner scanner = new Scanner(System.in);
    private final AppRepository appRepository = AppRepository.load(DATA_PATH);
    private final CurrentSessionAccessor session = new CurrentSessionAccessor();

    private final UserService userService = new UserService(session, appRepository);
    private final UserWalletService userWalletService = new UserWalletService(session, appRepository);
    private final MoneyCategoryService categoryService = new MoneyCategoryService(session, appRepository);
    private final MoneyLimitService limitService = new MoneyLimitService(categoryService, session, appRepository);
    private final MoneyTransactionService transactionService = new MoneyTransactionService(session, appRepository);
    private final FinanceService financeService = new FinanceService(userWalletService, transactionService, categoryService, limitService, session);

    private final Map<String, Command> commands = new LinkedHashMap<>();
    private boolean running = true;

    public ConsoleApp() {
        registerCommands();
    }

    public void run() {
        System.out.println("help для списка команд");

        while (running) {
            printPrompt();

            if (!scanner.hasNextLine()) {
                break;
            }

            var line = scanner.nextLine().trim();
            if (line.isEmpty()) {
                continue;
            }

            dispatch(line);
        }
    }

    private void printPrompt() {
        var user = session.getUser();

        if (user == null) {
            System.out.print("Гость> ");
            return;
        }
        System.out.print(user.getLogin() + "> ");
    }

    private void registerCommands() {
        addCommand("help", "help", "справка", this::cmdHelp);
        addCommand("register", "register <login> <password>", "зарегистрироваться и войти", this::cmdRegister);
        addCommand("login", "login <login> <password>", "войти", this::cmdLogin);
        addCommand("logout", "logout", "выйти", this::cmdLogout);
        addCommand("add-category", "add-category <name>", "добавить категорию", this::cmdCategory);
        addCommand("categories", "categories", "список категорий", this::cmdCategories);
        addCommand("add-limit", "add-limit <category> <amount>", "добавить лимит для категории", this::cmdAddLimit);
        addCommand("remove-limit", "remove-limit <category>", "удалить лимит категории", this::cmdRemoveLimit);
        addCommand("limits", "limits", "список лимитов", this::cmdLimits);
        addCommand("expense", "expense <category> <amount>", "добавить расход", this::cmdExpense);
        addCommand("income", "income <category> <amount>", "добавить доход", this::cmdIncome);
        addCommand("transactions", "transactions", "список транзакций", this::cmdTransactions);
        addCommand("report", "report [category1 category2 ...]", "отчёт по кошельку (или по категориям если указаны)", this::cmdReport);
        addCommand("file-report", "file-report <file> [category1 category2 ...]", "отчёт по кошельку в файл (или по категориям если указаны)", this::cmdFileReport);
        addCommand("exit", "exit", "выход", this::cmdExit);
    }

    private void addCommand(String name, String usage, String description, Consumer<String[]> action) {
        commands.put(name, new Command(name, usage, description, action));
    }

    private void dispatch(String line) {
        var parts = line.split("\\s+", 2);
        var commandName = parts[0].toLowerCase();

        var command = commands.get(commandName);
        if (command == null) {
            System.out.println("Неизвестная команда: " + commandName);
            return;
        }

        var args = parts.length > 1 ? parts[1].split("\\s+") : new String[0];

        try {
            command.action().accept(args);
            appRepository.save(DATA_PATH);
        } catch (Exception e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    private void cmdHelp(String[] args) {
        System.out.println("Доступные команды:");
        for (var command : commands.values()) {
            System.out.printf("  %-38s %s%n", command.usage(), command.description());
        }
    }

    private void cmdRegister(String[] args) {
        requireArgs(args, 2, "register <login> <password>");

        userService.create(args[0], args[1]);
        userWalletService.setup();

        System.out.println("Зарегистрирован и выполнен вход: " + session.getUser().getLogin());
    }

    private void cmdLogin(String[] args) {
        requireArgs(args, 2, "login <login> <password>");

        userService.login(args[0], args[1]);
        userWalletService.setup();

        System.out.println("Вход выполнен: " + session.getUser().getLogin());
    }

    private void cmdLogout(String[] args) {
        session.clear();
        System.out.println("Выход выполнен");
    }

    private void cmdCategory(String[] args) {
        requireArgs(args, 1, "add-category <name>");
        requireAuthenticated();

        var category = categoryService.create(args[0]);
        System.out.println("Создана категория: " + category.getName());
    }

    private void cmdCategories(String[] args) {
        requireAuthenticated();

        var categories = categoryService.getAll();
        if (categories.isEmpty()) {
            System.out.println("Категорий нет");
            return;
        }

        System.out.printf("%-38s %s%n", "id", "название");
        for (var category : categories) {
            System.out.printf("%-38s %s%n", category.getId(), category.getName());
        }
    }

    private void cmdAddLimit(String[] args) {
        requireArgs(args, 2, "add-limit <category> <amount>");
        requireAuthenticated();

        var category = categoryService.getByName(args[0]);
        var amount = parsePositiveAmount(args[1]);

        var limit = limitService.create(category, amount);
        System.out.println("Лимит для категории " + category.getName() + ": " + limit.getLimit().toPlainString());
    }

    private void cmdRemoveLimit(String[] args) {
        requireArgs(args, 1, "remove-limit <category>");
        requireAuthenticated();

        var category = categoryService.getByName(args[0]);
        limitService.delete(category);
        System.out.println("Лимит для категории " + category.getName() + " удалён");
    }

    private void cmdLimits(String[] args) {
        requireAuthenticated();

        var limits = limitService.getAll();
        if (limits.isEmpty()) {
            System.out.println("Лимитов нет");
            return;
        }

        var categoryNames = categoryService.getAll().stream()
                .collect(Collectors.toMap(MoneyCategory::getId, MoneyCategory::getName));

        System.out.printf("%-38s %-20s %s%n", "id", "категория", "лимит");
        for (var limit : limits) {
            System.out.printf(
                    "%-38s %-20s %s%n",
                    limit.getId(),
                    categoryNames.get(limit.getCategoryId()),
                    limit.getLimit().toPlainString()
            );
        }
    }

    private void cmdExpense(String[] args) {
        requireArgs(args, 2, "expense <category> <amount>");
        requireAuthenticated();

        var category = categoryService.getByName(args[0]);
        var amount = parsePositiveAmount(args[1]);

        var result = financeService.createExpense(category, amount);
        printTransactionResult("Расход", result);
    }

    private void cmdIncome(String[] args) {
        requireArgs(args, 2, "income <category> <amount>");
        requireAuthenticated();

        var category = categoryService.getByName(args[0]);
        var amount = parsePositiveAmount(args[1]);

        var result = financeService.createIncome(category, amount);
        printTransactionResult("Доход", result);
    }

    private void printTransactionResult(String type, MoneyTransactionResult result) {
        var wallet = session.getWallet();

        System.out.printf(
                "%s: %s, Категория: %s, Баланс: %s%n",
                type,
                result.transaction().getAmount().abs().toPlainString(),
                result.category().getName(),
                wallet.getBalance().toPlainString()
        );

        if (!result.warnings().isEmpty()) {
            System.out.println("Предупреждения:");
            for (var warning : result.warnings()) {
                System.out.println("- " + switch (warning) {
                    case NegativeBalance -> "Баланс кошелька стал отрицательным";
                    case CategoryLimitReached -> "Достигнут лимит по категории ";
                });
            }
        }
    }

    private void cmdTransactions(String[] args) {
        requireAuthenticated();

        var transactions = transactionService.getAll();
        if (transactions.isEmpty()) {
            System.out.println("Транзакций нет");
            return;
        }

        var categoryNames = categoryService.getAll().stream()
                .collect(Collectors.toMap(MoneyCategory::getId, MoneyCategory::getName));

        System.out.printf("%-38s %-20s %-12s %s%n", "id", "категория", "сумма", "время");
        for (var transaction : transactions) {
            System.out.printf(
                    "%-38s %-20s %-12s %s%n",
                    transaction.getId(),
                    categoryNames.get(transaction.getCategoryId()),
                    transaction.getAmount().toPlainString(),
                    transaction.getTimestamp()
            );
        }
    }

    private void cmdReport(String[] args) {
        requireAuthenticated();

        var report = financeService.createReport(parseCategories(args));
        System.out.print(report);
    }

    private void cmdFileReport(String[] args) {
        requireArgs(args, 1, "file-report <file> [category1 category2 ...]");
        requireAuthenticated();

        var path = args[0];
        var categoryNames = Arrays.copyOfRange(args, 1, args.length);

        var report = financeService.createReport(parseCategories(categoryNames));

        try (var writer = new PrintWriter(path, StandardCharsets.UTF_8)) {
            writer.print(report);
        } catch (IOException e) {
            throw new RuntimeException("Не удалось записать отчёт в " + path, e);
        }

        System.out.println("Отчёт сохранён в " + path);
    }

    private List<MoneyCategory> parseCategories(String[] names) {
        if (names.length == 0) {
            return null;
        }
        var categories = new ArrayList<MoneyCategory>(names.length);
        for (var name : names) {
            categories.add(categoryService.getByName(name));
        }
        return categories;
    }

    private void cmdExit(String[] args) {
        running = false;
    }

    private void requireAuthenticated() {
        if (!session.isAuthenticated()) {
            throw new IllegalStateException("Требуется авторизация");
        }
    }

    private static void requireArgs(String[] args, int count, String usage) {
        if (args.length < count) {
            throw new IllegalArgumentException("Использование: " + usage);
        }
    }

    private static BigDecimal parsePositiveAmount(String raw) {
        try {
            var amount = new BigDecimal(raw);
            if (amount.signum() <= 0) {
                throw new IllegalArgumentException("Сумма должна быть положительной");
            }
            return amount;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Некорректная сумма: " + raw);
        }
    }
}
