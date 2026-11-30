package com.personalfinancemanager.model;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import java.time.LocalDate;

//базовый класс для операций
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = Income.class, name = "income"),
        @JsonSubTypes.Type(value = Expense.class, name = "expense")
})
public abstract class Transaction {
    private final double amount;
    private final String categoryName;
    private final LocalDate date;
    private final String note;

    protected Transaction(double amount, String categoryName, LocalDate date, String note) {
        this.amount = amount;
        this.categoryName = categoryName;
        this.date = date;
        this.note = note;
    }

    public double getAmount() {
        return amount;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getNote() {
        return note;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "{" + amount + " руб., " + categoryName
                + ", " + date + ", «" + note + "»}";
    }
}
