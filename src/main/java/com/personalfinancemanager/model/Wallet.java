package com.personalfinancemanager.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// кошелёк - категории, операции и бюджеты. Привязан к пользователю через логин владельца
public class Wallet {
    private final String ownerLogin; // логин владельца

    private final List<Category> categories = new ArrayList<>();  // категории пользователя
    private final List<Transaction> transactions = new ArrayList<>(); // все операции
    private final Map<String, Budget> budgets = new HashMap<>(); // бюджеты: ключ — имя категории

    public Wallet(String ownerLogin) {
        this.ownerLogin = ownerLogin;
    }

    public String getOwnerLogin() {
        return ownerLogin;
    }

    // категории

    public boolean addCategory(Category category) {  // возвращает false, если категория с таким именем уже есть
        if (findCategory(category.getName()) != null) {
            return false; // дубликат не пропускаем
        }
        categories.add(category);
        return true;
    }

    public Category findCategory(String name) { // ищет категорию по имени и если не нашлась вернёт null
        for (Category c : categories) {  // перебираем категории по очереди
            if (c.getName().equals(name)) { // сравниваем имена
                return c;
            }
        }
        return null;   // не нашли
    }

    public List<Category> getCategories() { // отдаём копию списка, а не сам список — инкапсуляция
        return new ArrayList<>(categories);
    }

    public boolean hasCategory(String name) {
        return findCategory(name) != null;
    }


    public void removeCategory(String name) {  // удаляет категорию по имени
        categories.removeIf(c -> c.getName().equals(name));
    }

    // операции

    public void addTransaction(Transaction transaction) {
        transactions.add(transaction);
    }

    public List<Transaction> getTransactions() {
        return new ArrayList<>(transactions); // копия
    }

    public double getIncomeTotal() {   // сумма доходов
        double sum = 0;
        for (Transaction t : transactions) {
            if (t instanceof Income) { // проверяет, что объект — Income
                sum += t.getAmount();
            }
        }
        return sum;
    }

    public double getExpenseTotal() {     // сумма расходов
        double sum = 0;
        for (Transaction t : transactions) {
            if (t instanceof Expense) {
                sum += t.getAmount();
            }
        }
        return sum;
    }

    public double getBalance() {  // Баланс = доходы − расходы
        return getIncomeTotal() - getExpenseTotal();
    }

    public void addOrUpdateBudget(Budget budget) {  // если бюджет уже был — перезапишется
        budgets.put(budget.getCategoryName(), budget);
    }

    public Budget getBudget(String categoryName) {
        return budgets.get(categoryName);
    }

    // Удаляет бюджет по имени категории.
    public void removeBudget(String categoryName) {
        budgets.remove(categoryName);
    }

    public Map<String, Budget> getBudgets() {
        return new HashMap<>(budgets);  // копия
    }
}
