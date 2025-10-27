package com.example.calculations;

import com.example.calculations.utils.Password;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import static com.example.calculations.MainApp.getConnection;

public class Database {

    public static boolean authenticateUser(String username, String password) {
        String query = "SELECT id, password, role FROM users WHERE username = ?";

        try (PreparedStatement stmt = getConnection().prepareStatement(query)) {
            stmt.setString(1, username);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    String storedPassword = rs.getString("password");
                    if (Password.verifyPassword(password, storedPassword)) {
                        Session.login(rs.getInt("id"), username, rs.getString("role"));
                        return true;
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Ошибка аутентификации: " + e.getMessage());
        }
        return false;
    }

    public static boolean registerUser(String username, String password, String email) {
        String query = "INSERT INTO users (username, password, email, role) VALUES (?, ?, ?, 'USER')";

        try (PreparedStatement stmt = getConnection().prepareStatement(query)) {
            String hashedPassword = Password.hashPassword(password);

            stmt.setString(1, username);
            stmt.setString(2, hashedPassword);
            stmt.setString(3, email);

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Ошибка регистрации: " + e.getMessage());
            return false;
        }
    }

    public static boolean saveHistory(String calculator, String inputData, String result) {
        String query = "INSERT INTO history (calculator, input_data, result, user_id) VALUES (?, ?, ?, ?)";

        try (PreparedStatement stmt = getConnection().prepareStatement(query)) {
            stmt.setString(1, calculator);
            stmt.setString(2, inputData);
            stmt.setString(3, result);
            stmt.setInt(4, Session.getUserId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Ошибка сохранения истории: " + e.getMessage());
            return false;
        }
    }

    public static ResultSet loadHistory(String calculatorFilter) throws SQLException {
        Connection conn = getConnection();
        String sql;
        PreparedStatement stmt;

        if (Session.isAdmin()) {
            sql = "SELECT h.id, h.calculator, h.input_data, h.result, u.username, h.created_at " +
                    "FROM history h JOIN users u ON h.user_id = u.id ";
            if (!"Все".equalsIgnoreCase(calculatorFilter)) {
                sql += "WHERE h.calculator = ? ";
                sql += "ORDER BY h.created_at DESC";
                stmt = conn.prepareStatement(sql);
                stmt.setString(1, calculatorFilter);
            } else {
                sql += "ORDER BY h.created_at DESC";
                stmt = conn.prepareStatement(sql);
            }
        } else {
            sql = "SELECT h.id, h.calculator, h.input_data, h.result, u.username, h.created_at " +
                    "FROM history h JOIN users u ON h.user_id = u.id " +
                    "WHERE h.user_id = ? ";
            if (!"Все".equalsIgnoreCase(calculatorFilter)) {
                sql += "AND h.calculator = ? ";
            }
            sql += "ORDER BY h.created_at DESC";
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, Session.getUserId());
            if (!"Все".equalsIgnoreCase(calculatorFilter)) {
                stmt.setString(2, calculatorFilter);
            }
        }

        return stmt.executeQuery();
    }
}
