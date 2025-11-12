package com.flightapp.dao;

import com.flightapp.Database;
import com.flightapp.models.User;
import com.flightapp.utils.SecureAuthUtil;
import java.sql.*;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class UserDAO {
    // In-memory fallback when DB is unavailable
    private static final Map<String, UserInfo> inMemoryUsers = new ConcurrentHashMap<>();

    private static class UserInfo {
        int id;
        String email;
        String passwordHash;
        String fullName;
        String userType;

        UserInfo(int id, String email, String passwordHash, String fullName, String userType) {
            this.id = id;
            this.email = email;
            this.passwordHash = passwordHash;
            this.fullName = fullName;
            this.userType = userType;
        }
    }

    public static User authenticate(String email, String password) throws SQLException {
        System.out.println("[UserDAO] Authenticating user: " + email);

        String sql = "SELECT id, email, full_name, user_type, password FROM users WHERE email = ?";
        try (Connection conn = Database.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    String storedHash = rs.getString("password");
                    // verify using SecureAuthUtil so hashing algorithm is centralized
                    boolean ok = SecureAuthUtil.verifyPassword(password, storedHash);
                    if (ok) {
                        User user = new User();
                        user.id = rs.getInt("id");
                        user.email = rs.getString("email");
                        user.fullName = rs.getString("full_name");
                        user.userType = rs.getString("user_type");
                        System.out.println("[UserDAO] Authentication successful for user: " + email + " (Type: "
                                + user.userType + ")");
                        return user;
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("[UserDAO] Database connection failed, using in-memory fallback: " + e.getMessage());
            // Fallback to in-memory
            UserInfo userInfo = inMemoryUsers.get(email);
            if (userInfo != null && SecureAuthUtil.verifyPassword(password, userInfo.passwordHash)) {
                User user = new User();
                user.id = userInfo.id;
                user.email = userInfo.email;
                user.fullName = userInfo.fullName;
                user.userType = userInfo.userType;
                System.out.println("[UserDAO] Authentication successful (in-memory) for user: " + email);
                return user;
            }
        }

        System.out.println("[UserDAO] Authentication failed for user: " + email);
        return null;
    }

    public static User register(String email, String password, String fullName) throws SQLException {
        System.out.println("[UserDAO] Registering new user: " + email);

        String hashedPassword = SecureAuthUtil.hashPassword(password);

        // Try to store in database
        String checkSql = "SELECT id FROM users WHERE email = ?";
        try (Connection conn = Database.getConnection();
                PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
            checkStmt.setString(1, email);
            try (ResultSet rs = checkStmt.executeQuery()) {
                if (rs.next()) {
                    System.out.println("[UserDAO] User already exists: " + email);
                    throw new SQLException("User with this email already exists");
                }
            }

            // Insert new user with hashed password
            String insertSql = "INSERT INTO users (email, password, full_name, user_type) VALUES (?, ?, ?, ?)";
            try (PreparedStatement stmt = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setString(1, email);
                stmt.setString(2, hashedPassword);
                stmt.setString(3, fullName);
                stmt.setString(4, "user");

                int affectedRows = stmt.executeUpdate();
                if (affectedRows == 0) {
                    System.out.println("[UserDAO] Registration failed: no rows affected");
                    throw new SQLException("Registration failed");
                }

                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        User user = new User();
                        user.id = generatedKeys.getInt(1);
                        user.email = email;
                        user.fullName = fullName;
                        user.userType = "user";
                        System.out
                                .println("[UserDAO] User registered successfully: " + email + " (ID: " + user.id + ")");
                        return user;
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("[UserDAO] Database registration failed, using in-memory fallback: " + e.getMessage());

            // Check in-memory first
            if (inMemoryUsers.containsKey(email)) {
                throw new SQLException("User with this email already exists");
            }

            // Create user in memory
            int userId = inMemoryUsers.size() + 1;
            User user = new User();
            user.id = userId;
            user.email = email;
            user.fullName = fullName;
            user.userType = "user";
            inMemoryUsers.put(email, new UserInfo(userId, email, hashedPassword, fullName, "user"));
            System.out
                    .println("[UserDAO] User registered successfully (in-memory): " + email + " (ID: " + user.id + ")");
            return user;
        }

        throw new SQLException("Registration failed: could not retrieve user ID");
    }

    public static User getById(int userId) throws SQLException {
        System.out.println("[UserDAO] Fetching user by ID: " + userId);
        String sql = "SELECT id, email, full_name, user_type FROM users WHERE id = ?";

        try (Connection conn = Database.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    User user = new User();
                    user.id = rs.getInt("id");
                    user.email = rs.getString("email");
                    user.fullName = rs.getString("full_name");
                    user.userType = rs.getString("user_type");
                    System.out.println("[UserDAO] User found: " + user.email);
                    return user;
                }
            }
        } catch (SQLException e) {
            System.out.println("[UserDAO] Error fetching user: " + e.getMessage());
            throw e;
        }

        System.out.println("[UserDAO] User not found: ID " + userId);
        return null;
    }
}
