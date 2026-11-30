package com.personalfinancemanager.service;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public final class Validator { // Класс для проверок ввода. null — всё хорошо. Иначе текст ошибки
    private Validator() { // Запрещаем создавать объекты Validator
    }

    public static Double parseAmount(String input) {
        if (input == null || input.isBlank()) {   // blank — пустая или из одних пробелов
            return null;
        }
        try {
            double value = Double.parseDouble(input.trim().replace(',', '.')); // можно писать и 1500.50, и 1500,50
            if (value <= 0) { // сумма должна быть больше нуля
                return null;
            }
            return value;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    // Превращает строку в дату. Пустая строка - сегодняшняя дата
    public static LocalDate parseDate(String input) {
        if (input == null || input.isBlank()) {
            return LocalDate.now(); // текущая дата
        }
        try {
            return LocalDate.parse(input.trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    public static String checkLogin(String login) { // проверка логина
        if (login == null || login.isBlank()) {
            return "Логин не может быть пустым";
        }
        if (login.length() < 3) {
            return "Логин должен быть не короче 3 символов";
        }
        if (login.contains(" ")) {
            return "Логин не должен содержать пробелов";
        }
        return null;
    }

    public static String checkPassword(String password) {  // проверка пароля
        if (password == null || password.isBlank()) {
            return "Пароль не может быть пустым";
        }
        if (password.length() < 4) {
            return "Пароль должен быть не короче 4 символов";
        }
        return null;
    }

    public static String checkText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            return fieldName + " не может быть пустым";
        }
        return null;
    }
}
