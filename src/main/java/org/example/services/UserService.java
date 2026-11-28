package org.example.services;

import org.example.CurrentSessionAccessor;
import org.example.models.User;
import org.example.repositories.UserRepository;

public final class UserService {
    private final CurrentSessionAccessor currentSessionAccessor;
    private final UserRepository repository;

    public UserService(CurrentSessionAccessor currentSessionAccessor, UserRepository repository) {
        this.currentSessionAccessor = currentSessionAccessor;
        this.repository = repository;
    }

    public void create(String login, String password) {
        validateLogin(login);
        validatePassword(password);

        var isExist = repository.getAllUsers().stream()
                .anyMatch(u -> u.getLogin().equalsIgnoreCase(login));

        if (isExist) {
            throw new IllegalArgumentException("Пользователь с логином " + login + " уже существует");
        }

        var user = new User(login, password);
        repository.add(user);
        currentSessionAccessor.clear();
        currentSessionAccessor.set(user);
    }

    public void login(String login, String password) {
        validateLogin(login);
        validatePassword(password);

        var user = repository.getAllUsers().stream()
                .filter(u -> u.getLogin().equalsIgnoreCase(login))
                .findFirst();

        if (user.isEmpty() || !user.get().checkPassword(password)) {
            throw new IllegalArgumentException("Неверный логин или пароль");
        }

        currentSessionAccessor.clear();
        currentSessionAccessor.set(user.get());
    }

    private static void validateLogin(String login) {
        if (login == null || login.isEmpty()) {
            throw new IllegalArgumentException("Логин не может быть пустым");
        }
    }

    private static void validatePassword(String password) {
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Пароль не может быть пустым");
        }
    }
}
