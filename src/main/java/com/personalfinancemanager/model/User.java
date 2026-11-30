package com.personalfinancemanager.model;

import java.util.Objects;

// ппользователь системы - хранит логин и пароль
public class User {
    private final String login; // логин задаётся один раз и не меняется
    private String password;   // пароль можно сменить

    // конструктор - вызывается через new и заполняет поля объекта
    public User(String login, String password) {
        this.login = login;    // this.login — поле объекта; login — параметр конструктора
        this.password = password;
    }

    // геттер — публичный способ прочитать приватное поле.
    public String getLogin() {
        return login;
    }

    public String getPassword() {
        return password;
    }

    // сеттер — публичный способ изменить приватное поле
    public void setPassword(String newPassword) {
        this.password = newPassword;
    }

    // два пользователя считаются одним, если совпадут логины
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false; //
        User other = (User) o;
        return Objects.equals(login, other.login);
    }

    @Override
    public int hashCode() {
        return Objects.hash(login);   // равные объекты обязаны иметь одинаковый hashCode
    }

    @Override
    public String toString() {
        return "User{login='" + login + "'}";
    }
}
