package com.mycompany.crsproject.service;

import com.mycompany.crsproject.model.User;

public final class SessionContext {

    private static volatile User currentUser;

    private SessionContext() {
        // prevent instantiation (static utility holder)
    }

    public static void setCurrentUser(User user) {
        // store logged-in user for permission checks
        currentUser = user;
    }

    public static User getCurrentUser() {
        // read current session user (may be null)
        return currentUser;
    }

    public static void clear() {
        // logout / clear current session
        currentUser = null;
    }
}
