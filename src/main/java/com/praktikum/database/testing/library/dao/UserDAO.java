package com.praktikum.database.testing.library.dao;

// Import classes untuk database operations dan model
import com.praktikum.database.testing.library.config.DatabaseConfig;
import com.praktikum.database.testing.library.model.User;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object (DAO) class untuk entity User
 * Menangani semua operasi CRUD (Create, Read, Update, Delete) untuk tabel users
 * Menggunakan PreparedStatement untuk prevent SQL injection
 */
public class UserDAO {

    /**
     * CREATE - Insert user baru ke database
     * @param user User object yang akan dibuat (tanpa userId)
     * @return User object yang sudah dibuat (dengan userId yang di-generate)
     * @throws SQLException jika operasi database gagal
     */
    public User create(User user) throws SQLException {
        // SQL query dengan RETURNING clause untuk mendapatkan generated ID
        String sql = "INSERT INTO users (username, email, full_name, phone, role, status) " +
                "VALUES (?, ?, ?, ?, ?, ?) " +
                "RETURNING user_id, registration_date, created_at, updated_at";

        // Try-with-resources untuk auto-close connection dan prepared statement
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            // Set parameter values untuk prepared statement
            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, user.getEmail());
            pstmt.setString(3, user.getFullName());
            pstmt.setString(4, user.getPhone());

            // Gunakan default value jika role null
            pstmt.setString(5, user.getRole() != null ? user.getRole() : "member");

            // Gunakan default value jika status null
            pstmt.setString(6, user.getStatus() != null ? user.getStatus() : "active");

            // Execute query dan dapatkan ResultSet
            ResultSet rs = pstmt.executeQuery();

            // Process ResultSet untuk mendapatkan generated values
            if (rs.next()) {
                // Set generated values ke user object
                user.setUserId(rs.getInt("user_id"));
                user.setRegistrationDate(rs.getTimestamp("registration_date"));
                user.setCreatedAt(rs.getTimestamp("created_at"));
                user.setUpdatedAt(rs.getTimestamp("updated_at"));
            }

            return user;
        }
    }

    /**
     * READ - Mencari user berdasarkan ID
     * @param userId ID user yang dicari
     * @return Optional containing User jika ditemukan, empty Optional jika tidak
     * @throws SQLException jika operasi database gagal
     */
    public Optional<User> findById(Integer userId) throws SQLException {
        // SQL query untuk select user by ID
        String sql = "SELECT * FROM users WHERE user_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            // Set parameter userId
            pstmt.setInt(1, userId);

            // Execute query
            ResultSet rs = pstmt.executeQuery();

            // Jika user ditemukan, map ResultSet ke User object
            if (rs.next()) {
                return Optional.of(mapResultSetToUser(rs));
            }

            // Return empty Optional jika user tidak ditemukan
            return Optional.empty();
        }
    }

    /**
     * READ - Mencari user berdasarkan username
     * @param username Username yang dicari
     * @return Optional containing User jika ditemukan, empty Optional jika tidak
     * @throws SQLException jika operasi database gagal
     */
    public Optional<User> findByUsername(String username) throws SQLException {
        String sql = "SELECT * FROM users WHERE username = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return Optional.of(mapResultSetToUser(rs));
            }

            return Optional.empty();
        }
    }

    /**
     * READ - Mencari user berdasarkan email
     * @param email Email yang dicari
     * @return Optional containing User jika ditemukan, empty Optional jika tidak
     * @throws SQLException jika operasi database gagal
     */
    public Optional<User> findByEmail(String email) throws SQLException {
        String sql = "SELECT * FROM users WHERE email = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return Optional.of(mapResultSetToUser(rs));
            }

            return Optional.empty();
        }
    }

    /**
     * READ - Mendapatkan semua users dari database
     * @return List of semua users, sorted by user_id
     * @throws SQLException jika operasi database gagal
     */
    public List<User> findAll() throws SQLException {
        String sql = "SELECT * FROM users ORDER BY user_id";
        List<User> users = new ArrayList<>();

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            // Iterate melalui semua rows di ResultSet
            while (rs.next()) {
                // Map setiap row ke User object dan tambahkan ke list
                users.add(mapResultSetToUser(rs));
            }
        }

        return users;
    }

    /**
     * READ - Mendapatkan users dengan role tertentu
     * @param role Role yang dicari (member, librarian, admin)
     * @return List of users dengan role yang ditentukan
     * @throws SQLException jika operasi database gagal
     */
    public List<User> findByRole(String role) throws SQLException {
        String sql = "SELECT * FROM users WHERE role = ? ORDER BY user_id";
        List<User> users = new ArrayList<>();

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, role);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }
        }

        return users;
    }

    /**
     * READ - Mendapatkan users dengan status tertentu
     * @param status Status yang dicari (active, inactive, suspended)
     * @return List of users dengan status yang ditentukan
     * @throws SQLException jika operasi database gagal
     */
    public List<User> findByStatus(String status) throws SQLException {
        String sql = "SELECT * FROM users WHERE status = ? ORDER BY user_id";
        List<User> users = new ArrayList<>();

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, status);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }
        }

        return users;
    }

    /**
     * UPDATE - Update data user yang sudah ada
     * @param user User object dengan data yang di-update
     * @return true jika update berhasil, false jika tidak ada user yang di-update
     * @throws SQLException jika operasi database gagal
     */
    public boolean update(User user) throws SQLException {
        // SQL query untuk update user
        String sql = "UPDATE users SET username = ?, email = ?, full_name = ?, " +
                "phone = ?, role = ?, status = ?, last_login = ? " +
                "WHERE user_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            // Set parameter values
            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, user.getEmail());
            pstmt.setString(3, user.getFullName());
            pstmt.setString(4, user.getPhone());
            pstmt.setString(5, user.getRole());
            pstmt.setString(6, user.getStatus());
            pstmt.setTimestamp(7, user.getLastLogin());
            pstmt.setInt(8, user.getUserId());

            // Execute update dan return apakah ada row yang affected
            return pstmt.executeUpdate() > 0;
        }
    }

    /**
     * UPDATE - Update username user
     * @param userId ID user yang akan di-update
     * @param newUsername Username baru
     * @return true jika update berhasil
     * @throws SQLException jika operasi database gagal
     */
    public boolean updateUsername(Integer userId, String newUsername) throws SQLException {
        String sql = "UPDATE users SET username = ? WHERE user_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, newUsername);
            pstmt.setInt(2, userId);

            return pstmt.executeUpdate() > 0;
        }
    }

    /**
     * UPDATE - Update email user
     * @param userId ID user yang akan di-update
     * @param newEmail Email baru
     * @return true jika update berhasil
     * @throws SQLException jika operasi database gagal
     */
    public boolean updateEmail(Integer userId, String newEmail) throws SQLException {
        String sql = "UPDATE users SET email = ? WHERE user_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, newEmail);
            pstmt.setInt(2, userId);

            return pstmt.executeUpdate() > 0;
        }
    }

    /**
     * UPDATE - Update status user
     * @param userId ID user yang akan di-update
     * @param newStatus Status baru (active, inactive, suspended)
     * @return true jika update berhasil
     * @throws SQLException jika operasi database gagal
     */
    public boolean updateStatus(Integer userId, String newStatus) throws SQLException {
        String sql = "UPDATE users SET status = ? WHERE user_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, newStatus);
            pstmt.setInt(2, userId);

            return pstmt.executeUpdate() > 0;
        }
    }

    /**
     * UPDATE - Update role user
     * @param userId ID user yang akan di-update
     * @param newRole Role baru (member, librarian, admin)
     * @return true jika update berhasil
     * @throws SQLException jika operasi database gagal
     */
    public boolean updateRole(Integer userId, String newRole) throws SQLException {
        String sql = "UPDATE users SET role = ? WHERE user_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, newRole);
            pstmt.setInt(2, userId);

            return pstmt.executeUpdate() > 0;
        }
    }

    /**
     * UPDATE - Update last login timestamp untuk user
     * @param userId ID user yang login
     * @return true jika update berhasil
     * @throws SQLException jika operasi database gagal
     */
    public boolean updateLastLogin(Integer userId) throws SQLException {
        String sql = "UPDATE users SET last_login = CURRENT_TIMESTAMP WHERE user_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            return pstmt.executeUpdate() > 0;
        }
    }

    /**
     * UPDATE - Update last login dengan custom timestamp
     * @param userId ID user yang login
     * @param loginTime Waktu login
     * @return true jika update berhasil
     * @throws SQLException jika operasi database gagal
     */
    public boolean updateLastLogin(Integer userId, Timestamp loginTime) throws SQLException {
        String sql = "UPDATE users SET last_login = ? WHERE user_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setTimestamp(1, loginTime);
            pstmt.setInt(2, userId);
            return pstmt.executeUpdate() > 0;
        }
    }

    /**
     * DELETE - Menghapus user berdasarkan ID
     * @param userId ID user yang akan dihapus
     * @return true jika delete berhasil, false jika tidak ada user yang dihapus
     * @throws SQLException jika operasi database gagal
     */
    public boolean delete(Integer userId) throws SQLException {
        String sql = "DELETE FROM users WHERE user_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            return pstmt.executeUpdate() > 0;
        }
    }

    /**
     * COUNT - Menghitung total jumlah users
     * @return jumlah total users
     * @throws SQLException jika operasi database gagal
     */
    public int countAll() throws SQLException {
        String sql = "SELECT COUNT(*) FROM users";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        }
    }

    /**
     * COUNT - Menghitung jumlah users dengan role tertentu
     * @param role Role yang akan dihitung
     * @return jumlah users dengan role tersebut
     * @throws SQLException jika operasi database gagal
     */
    public int countByRole(String role) throws SQLException {
        String sql = "SELECT COUNT(*) FROM users WHERE role = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, role);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        }
    }

    /**
     * COUNT - Menghitung jumlah users dengan status tertentu
     * @param status Status yang akan dihitung
     * @return jumlah users dengan status tersebut
     * @throws SQLException jika operasi database gagal
     */
    public int countByStatus(String status) throws SQLException {
        String sql = "SELECT COUNT(*) FROM users WHERE status = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, status);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        }
    }

    /**
     * SEARCH - Mencari users berdasarkan nama (case-insensitive)
     * @param name Keyword untuk search
     * @return List of users yang match search criteria
     * @throws SQLException jika operasi database gagal
     */
    public List<User> searchByName(String name) throws SQLException {
        String sql = "SELECT * FROM users WHERE LOWER(full_name) LIKE LOWER(?) ORDER BY full_name";
        List<User> users = new ArrayList<>();

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            // Use wildcard untuk partial matching
            pstmt.setString(1, "%" + name + "%");
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }
        }

        return users;
    }

    /**
     * SEARCH - Mencari users berdasarkan username (case-insensitive)
     * @param username Keyword untuk search
     * @return List of users yang match search criteria
     * @throws SQLException jika operasi database gagal
     */
    public List<User> searchByUsername(String username) throws SQLException {
        String sql = "SELECT * FROM users WHERE LOWER(username) LIKE LOWER(?) ORDER BY username";
        List<User> users = new ArrayList<>();

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, "%" + username + "%");
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }
        }

        return users;
    }

    /**
     * CHECK - Memeriksa apakah username sudah ada
     * @param username Username yang akan dicek
     * @return true jika username sudah ada
     * @throws SQLException jika operasi database gagal
     */
    public boolean usernameExists(String username) throws SQLException {
        String sql = "SELECT COUNT(*) FROM users WHERE username = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            return false;
        }
    }

    /**
     * CHECK - Memeriksa apakah email sudah ada
     * @param email Email yang akan dicek
     * @return true jika email sudah ada
     * @throws SQLException jika operasi database gagal
     */
    public boolean emailExists(String email) throws SQLException {
        String sql = "SELECT COUNT(*) FROM users WHERE email = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            return false;
        }
    }

    /**
     * Helper method untuk mapping ResultSet ke User object
     * @param rs ResultSet dari database query
     * @return User object yang sudah di-mapping
     * @throws SQLException jika mapping gagal
     */
    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        // Use builder pattern untuk membuat User object
        return User.builder()
                .userId(rs.getInt("user_id"))
                .username(rs.getString("username"))
                .email(rs.getString("email"))
                .fullName(rs.getString("full_name"))
                .phone(rs.getString("phone"))
                .role(rs.getString("role"))
                .status(rs.getString("status"))
                .registrationDate(rs.getTimestamp("registration_date"))
                .lastLogin(rs.getTimestamp("last_login"))
                .createdAt(rs.getTimestamp("created_at"))
                .updatedAt(rs.getTimestamp("updated_at"))
                .build();
    }

    /**
     * BATCH INSERT - Insert multiple users sekaligus
     * @param users List of users yang akan di-insert
     * @return List of users yang sudah di-insert (dengan generated IDs)
     * @throws SQLException jika operasi database gagal
     */
    public List<User> createBatch(List<User> users) throws SQLException {
        String sql = "INSERT INTO users (username, email, full_name, phone, role, status) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            for (User user : users) {
                pstmt.setString(1, user.getUsername());
                pstmt.setString(2, user.getEmail());
                pstmt.setString(3, user.getFullName());
                pstmt.setString(4, user.getPhone());
                pstmt.setString(5, user.getRole() != null ? user.getRole() : "member");
                pstmt.setString(6, user.getStatus() != null ? user.getStatus() : "active");
                pstmt.addBatch();
            }

            // Execute batch
            pstmt.executeBatch();

            // Get generated keys
            ResultSet rs = pstmt.getGeneratedKeys();
            int index = 0;

            while (rs.next()) {
                users.get(index).setUserId(rs.getInt(1));
                index++;
            }

            return users;
        }
    }

    /**
     * Get users dengan pagination
     * @param page Number of page (starting from 0)
     * @param size Page size
     * @return List of users untuk page tertentu
     * @throws SQLException jika operasi database gagal
     */
    public List<User> findAllWithPagination(int page, int size) throws SQLException {
        String sql = "SELECT * FROM users ORDER BY user_id LIMIT ? OFFSET ?";
        List<User> users = new ArrayList<>();

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, size);
            pstmt.setInt(2, page * size);

            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }
        }

        return users;
    }
}