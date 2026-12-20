package dao;

import model.User;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {

    public static String hashPassword(String plainPassword) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(plainPassword.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : digest) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not available", e);
        }
    }

    public boolean createUser(String username, String plainPassword, String role, String fullName) throws SQLException {
        String sql = "INSERT INTO users (username, password_hash, role, full_name) VALUES (?, ?, ?, ?)";
        String hashedPassword = hashPassword(plainPassword);

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username.trim());
            stmt.setString(2, hashedPassword);
            stmt.setString(3, role.trim().toUpperCase());
            stmt.setString(4, fullName.trim());
            return stmt.executeUpdate() > 0;
        }
    }

    public User authenticate(String username, String plainPassword) throws SQLException {
        String sql = "SELECT user_id, username, password_hash, role, full_name, created_at FROM users WHERE username = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username.trim());
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    String storedHash = rs.getString("password_hash");
                    if (storedHash.equals(hashPassword(plainPassword))) {
                        Timestamp ts = rs.getTimestamp("created_at");
                        LocalDateTime createdAt = ts != null ? ts.toLocalDateTime() : null;

                        return new User(
                                rs.getInt("user_id"),
                                rs.getString("username"),
                                storedHash,
                                rs.getString("role"),
                                rs.getString("full_name"),
                                createdAt
                        );
                    }
                }
            }
        }
        return null;
    }

    public List<User> getAllUsers() throws SQLException {
        String sql = "SELECT user_id, username, role, full_name FROM users ORDER BY user_id";
        List<User> users = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                User u = new User();
                u.setUserId(rs.getInt("user_id"));
                u.setUsername(rs.getString("username"));
                u.setRole(rs.getString("role"));
                u.setFullName(rs.getString("full_name"));
                users.add(u);
            }
        }
        return users;
    }

    public boolean updateUser(int userId, String username, String newPasswordOrBlank, String role, String fullName) throws SQLException {
        boolean updatePassword = (newPasswordOrBlank != null && !newPasswordOrBlank.isBlank());
        String sql = updatePassword
                ? "UPDATE users SET username = ?, password_hash = ?, role = ?, full_name = ? WHERE user_id = ?"
                : "UPDATE users SET username = ?, role = ?, full_name = ? WHERE user_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username.trim());
            if (updatePassword) {
                stmt.setString(2, hashPassword(newPasswordOrBlank));
                stmt.setString(3, role);
                stmt.setString(4, fullName.trim());
                stmt.setInt(5, userId);
            } else {
                stmt.setString(2, role);
                stmt.setString(3, fullName.trim());
                stmt.setInt(4, userId);
            }

            return stmt.executeUpdate() > 0;
        }
    }

    public boolean deleteUser(int userId) throws SQLException {
        String sql = "DELETE FROM users WHERE user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            return stmt.executeUpdate() > 0;
        }
    }
}