package org.example.repositories;

import org.example.models.User;

import java.util.Collection;

public interface UserRepository {
    Collection<User> getAllUsers();

    void add(User user);
}