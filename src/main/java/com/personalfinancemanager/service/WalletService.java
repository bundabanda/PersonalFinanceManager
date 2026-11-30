package com.personalfinancemanager.service;

import com.personalfinancemanager.model.Budget;
import com.personalfinancemanager.model.Category;
import com.personalfinancemanager.model.Expense;
import com.personalfinancemanager.model.Income;
import com.personalfinancemanager.model.Transaction;
import com.personalfinancemanager.model.User;
import com.personalfinancemanager.model.Wallet;
import com.personalfinancemanager.storage.FileStorage;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Сервис кошелька: добавление операций с проверками, бюджеты, статистика и оповещения
public class WalletService {
    // потрачено 80% лимита — начинаем предупреждать
    private static final double WARNING_THRESHOLD = 0.8;
    private final Map<String, Wallet> wallets = new HashMap<>();
    // Хранилище: отвечает за сохранение и загрузку кошельков из файлов.
    private final FileStorage storage = new FileStorage();

    // ---------- доступ к кошельку ----------

    // Возвращает кошелёк пользователя. Сначала пытаемся загрузить его из файла и если файла нет. создаём новый кошелёк и сохраняем его
    // Так обеспечивается привязка «один пользователь — один кошелёк и сохранение данных между запусками
    public Wallet getWallet(User user) {
        String login = user.getLogin();

        Wallet wallet = storage.load(login); // Пытаемся загрузить кошелёк из файла

        if (wallet == null) {
            // Файла нет — создаём новый пустой кошелёк и сохраняем его, чтобы файл появился на диске.
            wallet = new Wallet(login);
            storage.save(wallet);
        } else {
            // Загрузили из файла — запоминаем объект в нашем внутреннем словаре, чтобы сервис дальше работал с ним
            wallets.put(login, wallet);
        }
        return wallet;
    }

    // добавление операций

    // Добавляет доход. Возвращает null при успехе или текст ошибки.
    public String addIncome(Wallet wallet, double amount, String categoryName,
                            LocalDate date, String note) {
        String error = checkOperation(wallet, amount, categoryName);
        if (error != null) {
            return error;
        }
        wallet.addTransaction(new Income(amount, categoryName, date, note));
        storage.save(wallet);   // изменения кошелька сразу пишем в файл
        return null;
    }

    // Добавляет расход
    public String addExpense(Wallet wallet, double amount, String categoryName,
                             LocalDate date, String note) {
        String error = checkOperation(wallet, amount, categoryName);
        if (error != null) {
            return error;
        }
        wallet.addTransaction(new Expense(amount, categoryName, date, note));
        storage.save(wallet);  // изменения кошелька пишем в файл
        return null;
    }

    // Общая проверка : сумма и категория
    private String checkOperation(Wallet wallet, double amount, String categoryName) {
        if (amount <= 0) {
            return "Сумма должна быть положительным числом";
        }
        // Операцию можно вносить только в существующую категорию
        if (!wallet.hasCategory(categoryName)) {
            return "Категория «" + categoryName + "» не найдена. Сначала добавьте её (команда add-category)";
        }
        return null;
    }

    // ---------- категории ----------

    public String addCategory(Wallet wallet, String name) {
        String error = Validator.checkText(name, "Название категории");
        if (error != null) {
            return error;
        }
        if (!wallet.addCategory(new Category(name.trim()))) {
            return "Категория «" + name + "» уже существует";
        }
        storage.save(wallet); // изменения кошелька пишем в файл
        return null;
    }

    // Удаляет категорию, если по ней нет операций
    public String removeCategory(Wallet wallet, String name) {
        if (!wallet.hasCategory(name)) {
            return "Категория «" + name + "» не найдена";
        }
        // Контроль логики: удалять категорию с операциями опасно, статистика перестала бы сходиться
        for (Transaction t : wallet.getTransactions()) {
            if (t.getCategoryName().equals(name)) {
                return "Нельзя удалить категорию «" + name + "»: по ней уже есть операции";
            }
        }
        wallet.removeCategory(name); // убираем бюджет по удалённой категории
        wallet.removeBudget(name);
        storage.save(wallet);  // изменения кошелька сразу пишем в файл
        return null;
    }

    // бюджеты

    // Устанавливает или изменяет лимит по категории
    public String setBudget(Wallet wallet, String categoryName, double limit) {
        if (limit <= 0) {
            return "Лимит должен быть положительным числом";
        }
        if (!wallet.hasCategory(categoryName)) {
            return "Категория «" + categoryName + "» не найдена";
        }
        // addOrUpdateBudget сам решает: новый это бюджет или правка старого
        wallet.addOrUpdateBudget(new Budget(categoryName, limit));
        storage.save(wallet);   // изменения кошелька сразу пишем в файл
        return null;
    }

    public String removeBudget(Wallet wallet, String categoryName) {
        if (wallet.getBudget(categoryName) == null) {
            return "Бюджета по категории «" + categoryName + "» нет";
        }
        wallet.removeBudget(categoryName);
        storage.save(wallet);   // изменения кошелька сразу пишем в файл
        return null;
    }

    // статистика

    // Траты по каждой категории за период. from/to могут быть null — тогда без границы.
    public Map<String, Double> getExpenseByCategory(Wallet wallet, LocalDate from, LocalDate to) {
        Map<String, Double> result = new HashMap<>();
        for (Transaction t : wallet.getTransactions()) {
            // Берём только расходы и только попавшие в период.
            if (t instanceof Expense && inPeriod(t.getDate(), from, to)) {
                // getOrDefault: если категории ещё нет в словаре
                double spent = result.getOrDefault(t.getCategoryName(), 0.0);
                result.put(t.getCategoryName(), spent + t.getAmount());
            }
        }
        return result;
    }

    // Проверка «дата попадает в период»: обе границы необязательны.
    private boolean inPeriod(LocalDate date, LocalDate from, LocalDate to) {
        if (from != null && date.isBefore(from)) {   // раньше начала периода
            return false;
        }
        if (to != null && date.isAfter(to)) {   // позже конца периода
            return false;
        }
        return true;
    }

    // Готовый отчёт по категориям: суммы трат, остаток бюджета, процент от лимита. from/to — необязательные границы периода.
    public List<String> buildCategoryReport(Wallet wallet, LocalDate from, LocalDate to) {
        List<String> lines = new ArrayList<>();
        Map<String, Double> spentByCategory = getExpenseByCategory(wallet, from, to);

        if (spentByCategory.isEmpty()) {
            lines.add("За выбранный период расходов нет.");
            return lines;  // «корректное уведомление при отсутствии данных»
        }

        // Проходим по категориям, а не только по потраченным: по категории с бюджетом, но без трат тоже нужно показать остаток.
        for (Category c : wallet.getCategories()) {
            String name = c.getName();
            double spent = spentByCategory.getOrDefault(name, 0.0);
            String line = name + ": потрачено " + spent + " руб.";

            Budget budget = wallet.getBudget(name);
            if (budget != null) {  // бюджет по этой категории есть
                double percent = spent / budget.getLimit() * 100;
                double remainder = budget.getLimit() - spent;
                line += String.format(" | бюджет %.2f руб. | остаток %.2f руб. (%.0f%% лимита)",
                        budget.getLimit(), remainder, percent);
                if (spent > budget.getLimit()) {
                    line += " ⚠ ПРЕВЫШЕН";
                } else if (percent >= WARNING_THRESHOLD * 100) {
                    line += " ⚠ близко к лимиту";
                }
            }
            lines.add(line);
        }
        return lines;
    }

    // Сводка «доходы / расходы / баланс».
    public List<String> buildSummary(Wallet wallet) {
        List<String> lines = new ArrayList<>();
        lines.add("Доходы всего:  " + wallet.getIncomeTotal() + " руб.");
        lines.add("Расходы всего: " + wallet.getExpenseTotal() + " руб.");
        lines.add("Баланс:        " + wallet.getBalance() + " руб.");
        return lines;
    }

    // оповещения

    // Собирает список предупреждений: перерасход бюджета, приближение к лимиту (80%) и нулевой/отрицательный баланс.
    public List<String> getWarnings(Wallet wallet) {
        List<String> warnings = new ArrayList<>();

        // Предупреждения по каждому бюджету.
        for (Budget budget : wallet.getBudgets().values()) {
            double spent = 0;
            for (Transaction t : wallet.getTransactions()) {
                // Считаем траты только по категории этого бюджета.
                if (t instanceof Expense && t.getCategoryName().equals(budget.getCategoryName())) {
                    spent += t.getAmount();
                }
            }
            if (spent > budget.getLimit()) {
                // Перерасход: показываем, на сколько вышли за лимит.
                warnings.add("Бюджет «" + budget.getCategoryName() + "» ПРЕВЫШЕН на "
                        + String.format("%.2f", spent - budget.getLimit()) + " руб.");
            } else if (spent >= budget.getLimit() * WARNING_THRESHOLD) {
                warnings.add("Категория «" + budget.getCategoryName() + "»: израсходовано "
                        + String.format("%.0f%%", spent / budget.getLimit() * 100)
                        + " лимита — осталось "
                        + String.format("%.2f", budget.getLimit() - spent) + " руб.");
            }
        }

        // Предупреждение о нулевом или отрицательном балансе.
        if (wallet.getExpenseTotal() > 0 && wallet.getBalance() <= 0) {
            warnings.add("Баланс нулевой или отрицательный — новые расходы нежелательны");
        }
        return warnings;
    }
}
