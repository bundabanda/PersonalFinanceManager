package com.personalfinancemanager.service;

import com.personalfinancemanager.model.User;
import java.util.HashMap;
import java.util.Map;

// Сервис авторизации хранит зарегистрированных пользователей, пускать ли в систему
public class AuthService {
    private final Map<String, User> users = new HashMap<>();

    public String register(String login, String password) {  // регистрация пользовател
        String error = Validator.checkLogin(login); // общие проверки формата из Validator
        if (error != null) {
            return error;  // логин выдает ошибку — отдаём сообщение наверх
        }
        error = Validator.checkPassword(password);
        if (error != null) {
            return error;
        }
        if (users.containsKey(login)) {  // логин должен быть свободен
            return "Пользователь с таким логином уже существует";
        }
        users.put(login, new User(login, password));  // создаём пользователя и кладём в словарь
        return null;
    }

    public User login(String login, String password) {    // вход в систему. Возвращает объект User или null
        User user = users.get(login);  // ищем по логину
        if (user == null || !user.getPassword().equals(password)) {
            return null;
        }
        return user;
    }

    public boolean userExists(String login) {   // занят ли логин
        return users.containsKey(login);
    }
}
