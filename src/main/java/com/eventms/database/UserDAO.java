package com.eventms.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;

import com.eventms.model.Admin;
import com.eventms.model.Participant;
import com.eventms.model.User;

/**
 * UserDAO — handles all database operations for users.
 * DATA STRUCTURES used: ArrayList, HashMap (as per document requirements).
 */
public class UserDAO {

    private final Connection conn;

    // HashMap to cache login credentials (DATA STRUCTURE from document)
    private final HashMap<String, String> credentialsCache = new HashMap<>();

    public UserDAO() {
        this.conn = DatabaseManager.getInstance().getConnection();
        loadCredentialsCache();
    }

    /** Load all usernames and passwords into HashMap for fast login lookup */
    private void loadCredentialsCache() {
        credentialsCache.clear();
        try {
            PreparedStatement ps = conn.prepareStatement("SELECT username, password FROM users");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                // store lower-case key to support case-insensitive login
                credentialsCache.put(rs.getString("username").toLowerCase(), rs.getString("password"));
            }
            rs.close();
            ps.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /** Authenticate user — uses HashMap cache for fast lookup */
    public User authenticate(String username, String password) {
        if (username == null) return null;
        String cleanUsername = username.trim().toLowerCase();
        String cached = credentialsCache.get(cleanUsername);
        if (cached != null && cached.equals(password)) {
            User user = findByUsername(cleanUsername);
            if (user != null) return user;
        }

        // Fallback direct DB lookup (for cache consistency edge cases)
        try {
            PreparedStatement ps = conn.prepareStatement("SELECT username, password FROM users WHERE LOWER(username)=?");
            ps.setString(1, cleanUsername);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String dbPassword = rs.getString("password");
                if (dbPassword.equals(password)) {
                    // Update cache and return fully loaded user
                    credentialsCache.put(cleanUsername, dbPassword);
                    rs.close();
                    ps.close();
                    return findByUsername(cleanUsername);
                }
            }
            rs.close();
            ps.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    /** Find user by username */
    public User findByUsername(String username) {
        if (username == null) return null;
        try {
            PreparedStatement ps = conn.prepareStatement("SELECT * FROM users WHERE LOWER(username) = ?");
            ps.setString(1, username.trim().toLowerCase());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapResultSetToUser(rs);
            }
            rs.close();
            ps.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /** Register a new participant */
    public boolean registerParticipant(Participant p) {
        try {
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO users (username, password, email, phone, role, city) VALUES (?,?,?,?,?,?)"
            );
            ps.setString(1, p.getUsername());
            ps.setString(2, p.getPassword());
            ps.setString(3, p.getEmail());
            ps.setString(4, p.getPhone());
            ps.setString(5, "PARTICIPANT");
            ps.setString(6, p.getCity());
            int rows = ps.executeUpdate();
            if (rows > 0) {
                credentialsCache.put(p.getUsername(), p.getPassword()); // update cache
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /** Get all participants — returns ArrayList (DATA STRUCTURE) */
    public ArrayList<Participant> getAllParticipants() {
        ArrayList<Participant> list = new ArrayList<>();
        try {
            PreparedStatement ps = conn.prepareStatement("SELECT * FROM users WHERE role = 'PARTICIPANT'");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Participant p = new Participant();
                p.setUserId(rs.getInt("user_id"));
                p.setUsername(rs.getString("username"));
                p.setPassword(rs.getString("password"));
                p.setEmail(rs.getString("email"));
                p.setPhone(rs.getString("phone"));
                p.setCity(rs.getString("city"));
                list.add(p);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /** Check if username already exists */
    public boolean usernameExists(String username) {
        if (username == null) return false;
        return credentialsCache.containsKey(username.trim().toLowerCase());
    }

    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        String role = rs.getString("role");
        if ("ADMIN".equals(role)) {
            Admin a = new Admin();
            a.setUserId(rs.getInt("user_id"));
            a.setUsername(rs.getString("username"));
            a.setPassword(rs.getString("password"));
            a.setEmail(rs.getString("email"));
            a.setPhone(rs.getString("phone"));
            a.setAdminCode(rs.getString("admin_code"));
            return a;
        } else {
            Participant p = new Participant();
            p.setUserId(rs.getInt("user_id"));
            p.setUsername(rs.getString("username"));
            p.setPassword(rs.getString("password"));
            p.setEmail(rs.getString("email"));
            p.setPhone(rs.getString("phone"));
            p.setCity(rs.getString("city"));
            return p;
        }
    }
}
