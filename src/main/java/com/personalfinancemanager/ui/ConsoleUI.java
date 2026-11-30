package com.personalfinancemanager.ui;

import com.personalfinancemanager.model.User;
import com.personalfinancemanager.model.Wallet;
import com.personalfinancemanager.service.AuthService;
import com.personalfinancemanager.service.WalletService;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

public class ConsoleUI {
    private final AuthService auth;
    private final WalletService walletService;
    private User currentUser = null;
    private final Scanner scanner = new Scanner(System.in);

    public ConsoleUI(AuthService auth, WalletService walletService) {
        this.auth = auth;
        this.walletService = walletService;
    }

    public void start() {
        System.out.println("=== PersonalFinanceManager ===");
        System.out.println("Доступные команды:");
        System.out.println("  register <login> <password>  — регистрация");
        System.out.println("  login <login> <password>     — вход");
        System.out.println("  logout                      — выход");
        System.out.println("  add-income <sum> <category> [date] [note] — доход");
        System.out.println("  add-expense <sum> <category> [date] [note] — расход");
        System.out.println("  add-category <name>         — добавить категорию");
        System.out.println("  set-budget <category> <limit> — установить бюджет");
        System.out.println("  report [from] [to]          — отчёт по расходам");
        System.out.println("  summary                     — сводка (доходы/расходы/баланс)");
        System.out.println("  warnings                    — предупреждения");
        System.out.println("  help                        — показать команды");
        System.out.println("  exit                        — выход из программы");
        System.out.println();

        while (true) {
            System.out.print(currentUser != null ? "[" + currentUser.getLogin() + "] > " : "[guest] > ");
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) continue;

            String[] parts = line.split("\\s+");
            String command = parts[0].toLowerCase();

            try {
                switch (command) {
                    case "exit":
                        System.out.println("До свидания!");
                        return;
                    case "help":
                        printHelp();
                        break;
                    case "register":
                        handleRegister(parts);
                        break;
                    case "login":
                        handleLogin(parts);
                        break;
                    case "logout":
                        currentUser = null;
                        System.out.println("Вы вышли из системы.");
                        break;
                    case "add-income":
                    case "add-expense":
                        handleTransaction(parts, command.equals("add-income"));
                        break;
                    case "add-category":
                        handleAddCategory(parts);
                        break;
                    case "set-budget":
                        handleSetBudget(parts);
                        break;
                    case "report":
                        handleReport(parts);
                        break;
                    case "summary":
                        handleSummary();
                        break;
                    case "warnings":
                        handleWarnings();
                        break;
                    default:
                        System.out.println("Неизвестная команда. Введите help для списка.");
                }
            } catch (Exception e) {
                System.out.println("Ошибка при выполнении команды: " + e.getMessage());
            }
        }
    }

    private void printHelp() {
        // дублируем справку из start()
        System.out.println("Команды: register, login, logout, add-income, add-expense, add-category, set-budget, report, summary, warnings, help, exit");
    }

    private void handleRegister(String[] parts) {
        if (parts.length < 3) {
            System.out.println("Формат: register <login> <password>");
            return;
        }
        String login = parts[1];
        String password = parts[2];
        String error = auth.register(login, password);
        if (error == null) {
            System.out.println("Пользователь «" + login + "» успешно зарегистрирован.");
        } else {
            System.out.println("Ошибка регистрации: " + error);
        }
    }

    private void handleLogin(String[] parts) {
        if (parts.length < 3) {
            System.out.println("Формат: login <login> <password>");
            return;
        }
        String login = parts[1];
        String password = parts[2];
        User user = auth.login(login, password);
        if (user != null) {
            currentUser = user;
            System.out.println("Добро пожаловать, " + user.getLogin() + "!");
        } else {
            System.out.println("Неверный логин или пароль.");
        }
    }

    private void handleTransaction(String[] parts, boolean isIncome) {
        if (currentUser == null) {
            System.out.println("Сначала войдите в систему (login).");
            return;
        }
        if (parts.length < 3) {
            System.out.println(isIncome ? "Формат: add-income <сумма> <категория>" : "Формат: add-expense <сумма> <категория>");
            return;
        }

        double amount;
        try {
            // разрешаем и точку, и запятую
            amount = Double.parseDouble(parts[1].replace(',', '.'));
        } catch (NumberFormatException e) {
            System.out.println("Сумма должна быть числом.");
            return;
        }

        String category = parts[2];
        LocalDate date = LocalDate.now();
        String note = "";

        // опциональные дата и заметка
        if (parts.length >= 4) {
            String dateStr = parts[3];
            try {
                date = LocalDate.parse(dateStr);
            } catch (Exception e) { /* оставляем today */ }
        }
        if (parts.length >= 5) {
            note = String.join(" ", Arrays.copyOfRange(parts, 4, parts.length));
        }

        Wallet wallet = walletService.getWallet(currentUser);
        String error = isIncome
                ? walletService.addIncome(wallet, amount, category, date, note)
                : walletService.addExpense(wallet, amount, category, date, note);

        if (error == null) {
            System.out.println((isIncome ? "Доход" : "Расход") + " успешно добавлен.");
        } else {
            System.out.println("Ошибка: " + error);
        }
    }

    private void handleAddCategory(String[] parts) {
        if (currentUser == null) {
            System.out.println("Сначала войдите в систему.");
            return;
        }
        if (parts.length < 2) {
            System.out.println("Формат: add-category <название>");
            return;
        }
        String name = String.join(" ", Arrays.copyOfRange(parts, 1, parts.length));
        Wallet wallet = walletService.getWallet(currentUser);
        String error = walletService.addCategory(wallet, name);
        if (error == null) {
            System.out.println("Категория «" + name + "» добавлена.");
        } else {
            System.out.println("Ошибка: " + error);
        }
    }

    private void handleSetBudget(String[] parts) {
        if (currentUser == null) {
            System.out.println("Сначала войдите в систему.");
            return;
        }
        if (parts.length < 3) {
            System.out.println("Формат: set-budget <категория> <лимит>");
            return;
        }
        String category = parts[1];
        double limit;
        try {
            limit = Double.parseDouble(parts[2].replace(',', '.'));
        } catch (NumberFormatException e) {
            System.out.println("Лимит должен быть числом.");
            return;
        }
        Wallet wallet = walletService.getWallet(currentUser);
        String error = walletService.setBudget(wallet, category, limit);
        if (error == null) {
            System.out.println("Бюджет по категории «" + category + "» установлен.");
        } else {
            System.out.println("Ошибка: " + error);
        }
    }

    private void handleReport(String[] parts) {
        if (currentUser == null) {
            System.out.println("Сначала войдите в систему.");
            return;
        }
        LocalDate from = null, to = null;
        if (parts.length >= 2) {
            try { from = LocalDate.parse(parts[1]); } catch (Exception ignored) {}
        }
        if (parts.length >= 3) {
            try { to = LocalDate.parse(parts[2]); } catch (Exception ignored) {}
        }

        Wallet wallet = walletService.getWallet(currentUser);
        List<String> lines = walletService.buildCategoryReport(wallet, from, to);
        for (String l : lines) {
            System.out.println(l);
        }
    }

    private void handleSummary() {
        if (currentUser == null) {
            System.out.println("Сначала войдите в систему.");
            return;
        }
        Wallet wallet = walletService.getWallet(currentUser);
        List<String> lines = walletService.buildSummary(wallet);
        for (String l : lines) {
            System.out.println(l);
        }
    }

    private void handleWarnings() {
        if (currentUser == null) {
            System.out.println("Сначала войдите в систему.");
            return;
        }
        Wallet wallet = walletService.getWallet(currentUser);
        List<String> warnings = walletService.getWarnings(wallet);
        if (warnings.isEmpty()) {
            System.out.println("Предупреждений нет.");
        } else {
            for (String w : warnings) {
                System.out.println("⚠ " + w);
            }
        }
    }
}
