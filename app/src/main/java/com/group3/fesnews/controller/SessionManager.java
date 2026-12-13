package com.group3.fesnews.controller;

import com.group3.fesnews.model.Account;

public class SessionManager {
    private static SessionManager instance;
    private Account currentUser;

    private SessionManager() {}

    public static synchronized SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    public void login(Account account) {
        this.currentUser = account;
    }

    public void logout() {
        this.currentUser = null;
    }

    public Account getCurrentUser() {
        return currentUser;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public boolean isAdmin() {
        return currentUser != null && currentUser.isAdmin();
    }
}