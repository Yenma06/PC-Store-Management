package com.pcstore.dao;

import com.pcstore.config.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Small JDBC helper. Always use PreparedStatement placeholders for user-supplied values. */
public final class JdbcExecutor {
    @FunctionalInterface
    public interface TransactionWork<T> { T execute(Connection connection) throws SQLException; }

    private JdbcExecutor() { }

    public static List<Map<String, Object>> query(String sql, Object... params) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            return query(connection, sql, params);
        }
    }

    public static List<Map<String, Object>> query(Connection connection, String sql, Object... params) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, params);
            try (ResultSet result = statement.executeQuery()) {
                ResultSetMetaData meta = result.getMetaData();
                int count = meta.getColumnCount();
                List<Map<String, Object>> rows = new ArrayList<>();
                while (result.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    for (int i = 1; i <= count; i++) row.put(meta.getColumnLabel(i), result.getObject(i));
                    rows.add(row);
                }
                return rows;
            }
        }
    }

    public static int update(String sql, Object... params) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            return update(connection, sql, params);
        }
    }

    public static int update(Connection connection, String sql, Object... params) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, params);
            return statement.executeUpdate();
        }
    }

    /** Executes all work on one connection and commits or rolls back as a unit. */
    public static <T> T inTransaction(TransactionWork<T> work) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            boolean oldAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            try {
                T result = work.execute(connection);
                connection.commit();
                return result;
            } catch (SQLException ex) {
                connection.rollback();
                throw ex;
            } catch (RuntimeException ex) {
                connection.rollback();
                throw ex;
            } finally {
                connection.setAutoCommit(oldAutoCommit);
            }
        }
    }

    private static void bind(PreparedStatement statement, Object... params) throws SQLException {
        if (params == null) return;
        for (int i = 0; i < params.length; i++) statement.setObject(i + 1, params[i]);
    }
}
