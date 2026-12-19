package com.pcstore.config;

/** Shared authenticated employee session for the PC Store management application. */
public final class AppSession {
    private static long employeeId = -1L;
    private static long storeId = -1L;
    private static String fullName = "Chưa đăng nhập";
    private static String role = "GUEST";
    private static boolean authenticated;

    private AppSession() { }

    /** Non-authenticated identity used only for GUI Builder/design previews. */
    public static void startDesignSession() {
        employeeId = 1L;
        storeId = 1L;
        fullName = "Chế độ thiết kế";
        role = "ADMIN";
        authenticated = false;
    }

    public static void setAuthenticatedUser(long id, long store, String name, String userRole) {
        if (id <= 0 || store <= 0) {
            throw new IllegalArgumentException("Tài khoản nhân viên phải có mã nhân viên và cửa hàng hợp lệ.");
        }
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
    public static boolean isEmployee() { return employeeId > 0; }

    public static void clear() {
        employeeId = -1L;
        storeId = -1L;
        fullName = "Chưa đăng nhập";
        role = "GUEST";
        authenticated = false;
    }
}
