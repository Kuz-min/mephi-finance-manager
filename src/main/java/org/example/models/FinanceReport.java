package org.example.models;

import java.math.BigDecimal;
import java.util.List;

public record FinanceReport(
        BigDecimal income,
        BigDecimal expense,
        List<CategoryReport> incomes,
        List<CategoryReport> expenses) {
    public record CategoryReport(String name, BigDecimal balance, BigDecimal limit) {

    }

    @Override
    public String toString() {
        var builder = new StringBuilder();

        builder.append(String.format("%-10s %s%n", "Доходы:", income().toPlainString()));
        builder.append(String.format("%-10s %s%n", "Расходы:", expense().toPlainString()));
        builder.append(String.format("%-10s %s%n", "Баланс:", income().subtract(expense()).toPlainString()));

        builder.append(String.format("%nДоходы по категориям:%n"));
        if (incomes().isEmpty()) {
            builder.append(String.format("(нет данных)%n"));
        } else {
            builder.append(String.format("%-20s %s%n", "категория", "доход"));
            for (var detail : incomes()) {
                builder.append(String.format("%-20s %s%n", detail.name(), detail.balance().toPlainString()));
            }
        }

        builder.append(String.format("%nРасходы по категориям:%n"));
        if (expenses().isEmpty()) {
            builder.append(String.format("(нет данных)%n"));
        } else {
            builder.append(String.format("%-20s %-15s %-15s %s%n", "категория", "расход", "бюджет", "оставшийся бюджет"));
            for (var detail : expenses()) {
                var limit = detail.limit() == null ? "не задан" : detail.limit().toPlainString();
                var remainingLimit = detail.limit() == null ? "-" : detail.limit().subtract(detail.balance()).toPlainString();
                builder.append(String.format("%-20s %-15s %-15s %s%n", detail.name(), detail.balance().toPlainString(), limit, remainingLimit));
            }
        }

        return builder.toString();
    }
}
