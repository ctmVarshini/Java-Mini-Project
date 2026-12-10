package com.hostel.util;

import com.hostel.model.User;

public class SessionManager {
    private static String jwtToken;
    private static User currentUser;

    public static void setSession(String token, User user) {
        jwtToken = token;
        currentUser = user;
    }

    public static String getJwtToken() {
        return jwtToken;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static void clear() {
        jwtToken = null;
        currentUser = null;
    }
}
