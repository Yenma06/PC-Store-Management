package com.pcstore.config;

/** Temporary UI session. M1 connects this to the real login flow in F01. */
public final class AppSession {
    private static long employeeId = 1L;
    private static long storeId = 1L;
    private static String fullName = "Chế độ thiết kế";
    private static String role = "ADMIN";
    private static boolean authenticated;

    private AppSession() { }

    public static void startDesignSession() {
        employeeId = 1L;
        storeId = 1L;
        fullName = "Chế độ thiết kế";
        role = "ADMIN";
        authenticated = false;
    }

    public static void setAuthenticatedUser(long id, long store, String name, String userRole) {
        employeeId = id;
        storeId = store;
        fullName = name == null ? "" : name;
        role = userRole == null ? "SALES" : userRole;
        authenticated = true;
    }

    public static long getEmployeeId() { return employeeId; }
    public static long getStoreId() { return storeId; }
    public static String getFullName() { return fullName; }
    public static String getRole() { return role; }
    public static boolean isAuthenticated() { return authenticated; }

    public static void clear() {
        startDesignSession();
    }
}
