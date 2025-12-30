package com.praktikum.database.testing.library.service;

import com.praktikum.database.testing.library.dao.UserDAO;
import com.praktikum.database.testing.library.model.User;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Service layer untuk entity User
 * Menangani business logic user
 */
public class UserService {

    private final UserDAO userDAO;

    public UserService() {
        this.userDAO = new UserDAO();
    }

    /**
     * Registrasi user baru
     */
    public User registerUser(User user) throws SQLException {
        // Validasi sederhana
        if (user.getUsername() == null || user.getUsername().isBlank()) {
            throw new IllegalArgumentException("Username tidak boleh kosong");
        }

        if (user.getEmail() == null || user.getEmail().isBlank()) {
            throw new IllegalArgumentException("Email tidak boleh kosong");
        }

        return userDAO.create(user);
    }

    /**
     * Cari user berdasarkan ID
     */
    public Optional<User> getUserById(Integer userId) throws SQLException {
        return userDAO.findById(userId);
    }

    /**
     * Cari user berdasarkan username
     */
    public Optional<User> getUserByUsername(String username) throws SQLException {
        return userDAO.findByUsername(username);
    }

    /**
     * Ambil semua user
     */
    public List<User> getAllUsers() throws SQLException {
        return userDAO.findAll();
    }

    /**
     * Update data user
     */
    public boolean updateUser(User user) throws SQLException {
        if (user.getUserId() == null) {
            throw new IllegalArgumentException("User ID wajib diisi");
        }
        return userDAO.update(user);
    }

    /**
     * Hapus user
     */
    public boolean deleteUser(Integer userId) throws SQLException {
        return userDAO.delete(userId);
    }

    /**
     * Update last login user
     */
    public boolean updateLastLogin(Integer userId) throws SQLException {
        return userDAO.updateLastLogin(userId);
    }

    /**
     * Hitung total user
     */
    public int countAllUsers() throws SQLException {
        return userDAO.countAll();
    }
}
