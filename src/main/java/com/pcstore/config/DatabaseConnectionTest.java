package com.pcstore.config;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public final class DatabaseConnectionTest {
    private DatabaseConnectionTest() { }

    public static void main(String[] args) {
        try (Connection connection = DatabaseConnection.getConnection()) {
            System.out.println("SQL Server connection: OK");
            System.out.println("Database: " + connection.getCatalog());
            System.out.println("Tables: " + scalar(connection, "SELECT COUNT(*) FROM sys.tables WHERE is_ms_shipped = 0"));
            System.out.println("Products: " + scalar(connection, "SELECT COUNT(*) FROM dbo.products"));
            System.out.println("Employees: " + scalar(connection, "SELECT COUNT(*) FROM dbo.employees"));
        } catch (SQLException ex) {
            System.err.println("SQL Server connection: FAILED");
            System.err.println(ex.getMessage());
            ex.printStackTrace(System.err);
        }
    }

    private static long scalar(Connection c, String sql) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getLong(1) : 0L;
        }
    }
}
