package com.pcstore.config;

/** Shared application session for employees and customers. */
public final class AppSession {
    public enum AccountType { GUEST, EMPLOYEE, CUSTOMER }
    private static long employeeId=-1L;
    private static long customerId=-1L;
    private static long storeId=-1L;
    private static String fullName="Khách";
    private static String role="GUEST";
    private static AccountType accountType=AccountType.GUEST;
    private static boolean authenticated;

    private AppSession() { }

    public static void startDesignSession() {
        employeeId=1L; customerId=-1L; storeId=1L;
        fullName="Chế độ thiết kế"; role="ADMIN";
        accountType=AccountType.EMPLOYEE; authenticated=false;
    }

    /** Compatibility entry for employee authentication. */
    public static void setAuthenticatedUser(long id,long store,String name,String userRole) {
        employeeId=id; customerId=-1L; storeId=store;
        fullName=name==null?"":name; role=userRole==null?"SALES":userRole;
        accountType=AccountType.EMPLOYEE; authenticated=true;
    }

    public static void setAuthenticatedCustomer(long id,String name) {
        employeeId=-1L; customerId=id; storeId=-1L;
        fullName=name==null?"":name; role="CUSTOMER";
        accountType=AccountType.CUSTOMER; authenticated=true;
    }

    public static long getEmployeeId(){return employeeId;}
    public static long getCustomerId(){return customerId;}
    public static long getStoreId(){return storeId;}
    public static String getFullName(){return fullName;}
    public static String getRole(){return role;}
    public static AccountType getAccountType(){return accountType;}
    public static boolean isAuthenticated(){return authenticated;}
    public static boolean isEmployee(){return accountType==AccountType.EMPLOYEE;}
    public static boolean isCustomer(){return accountType==AccountType.CUSTOMER;}

    public static void clear() {
        employeeId=-1L; customerId=-1L; storeId=-1L;
        fullName="Khách"; role="GUEST";
        accountType=AccountType.GUEST; authenticated=false;
    }
}
