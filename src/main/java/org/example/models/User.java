package org.example.models;

import java.util.UUID;

public final class User {
    private final UUID id;
    private final String login;
    private final String password;

    public User(String login, String password) {
        this(UUID.randomUUID(), login, password);
    }

    public User(UUID id, String login, String password) {
        this.id = id;
        this.login = login;
        this.password = password;
    }

    public UUID getId() {
        return id;
    }

    public String getLogin() {
        return login;
    }

    public boolean checkPassword(String password) {
        return password.equals(this.password);
    }
}
