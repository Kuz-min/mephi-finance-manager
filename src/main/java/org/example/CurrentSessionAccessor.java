package org.example;

import org.example.models.User;
import org.example.models.Wallet;

public final class CurrentSessionAccessor {
    private User user;
    private Wallet wallet;

    public boolean isAuthenticated() {
        return user != null;
    }

    public User getUser() {
        return user;
    }

    public Wallet getWallet() {
        return wallet;
    }

    public void set(User user) {
        this.user = user;
    }

    public void set(Wallet wallet) {
        this.wallet = wallet;
    }

    public void clear() {
        this.user = null;
        this.wallet = null;
    }
}