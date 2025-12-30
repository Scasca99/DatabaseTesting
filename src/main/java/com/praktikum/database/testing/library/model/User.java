package com.praktikum.database.testing.library.model;

// Import annotations Lombok untuk mengurangi boilerplate code
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// Import Java SQL classes untuk handle timestamp
import java.sql.Timestamp;

/**
 * Entity class yang merepresentasikan tabel 'users' dalam database
 * Menggunakan Lombok annotations untuk generate getter, setter, constructor otomatis
 */
@Data // Lombok: Generate getter, setter, toString, equals, hashCode otomatis
@Builder // Lombok: Implement builder pattern untuk object creation
@NoArgsConstructor // Lombok: Generate constructor tanpa parameter
@AllArgsConstructor // Lombok: Generate constructor dengan semua parameter
public class User {
    // Primary key dari tabel users
    private Integer userId;

    // Username unik untuk login
    private String username;

    // Email unik untuk komunikasi
    private String email;

    // Nama lengkap user
    private String fullName;

    // Nomor telepon (optional)
    private String phone;

    // Role user: member, librarian, admin
    private String role;

    // Status akun: active, inactive, suspended
    private String status;

    // Tanggal pendaftaran user (auto-generated)
    private Timestamp registrationDate;

    // Tanggal login terakhir (optional)
    private Timestamp lastLogin;

    // Timestamp ketika record dibuat (auto-generated)
    private Timestamp createdAt;

    // Timestamp ketika record terakhir diupdate (auto-generated oleh trigger)
    private Timestamp updatedAt;

    /**
     * Custom builder method untuk create user dengan default values
     */
    public static UserBuilder builder() {
        return new UserBuilder();
    }

    /**
     * Custom builder class dengan default values
     */
    public static class UserBuilder {
        private String role = "member";
        private String status = "active";

        public UserBuilder role(String role) {
            this.role = role;
            return this;
        }

        public UserBuilder status(String status) {
            this.status = status;
            return this;
        }

        // Standard builder methods untuk field lainnya
        private Integer userId;
        private String username;
        private String email;
        private String fullName;
        private String phone;
        private Timestamp registrationDate;
        private Timestamp lastLogin;
        private Timestamp createdAt;
        private Timestamp updatedAt;

        public UserBuilder userId(Integer userId) {
            this.userId = userId;
            return this;
        }

        public UserBuilder username(String username) {
            this.username = username;
            return this;
        }

        public UserBuilder email(String email) {
            this.email = email;
            return this;
        }

        public UserBuilder fullName(String fullName) {
            this.fullName = fullName;
            return this;
        }

        public UserBuilder phone(String phone) {
            this.phone = phone;
            return this;
        }

        public UserBuilder registrationDate(Timestamp registrationDate) {
            this.registrationDate = registrationDate;
            return this;
        }

        public UserBuilder lastLogin(Timestamp lastLogin) {
            this.lastLogin = lastLogin;
            return this;
        }

        public UserBuilder createdAt(Timestamp createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public UserBuilder updatedAt(Timestamp updatedAt) {
            this.updatedAt = updatedAt;
            return this;
        }

        public User build() {
            return new User(userId, username, email, fullName, phone, role, status,
                    registrationDate, lastLogin, createdAt, updatedAt);
        }
    }

    /**
     * Helper method untuk check jika user adalah admin
     * @return true jika role adalah 'admin'
     */
    public boolean isAdmin() {
        return "admin".equals(this.role);
    }

    /**
     * Helper method untuk check jika user adalah librarian
     * @return true jika role adalah 'librarian'
     */
    public boolean isLibrarian() {
        return "librarian".equals(this.role);
    }

    /**
     * Helper method untuk check jika user adalah member
     * @return true jika role adalah 'member'
     */
    public boolean isMember() {
        return "member".equals(this.role);
    }

    /**
     * Helper method untuk check jika user account active
     * @return true jika status adalah 'active'
     */
    public boolean isActive() {
        return "active".equals(this.status);
    }

    /**
     * Helper method untuk check jika user account inactive
     * @return true jika status adalah 'inactive'
     */
    public boolean isInactive() {
        return "inactive".equals(this.status);
    }

    /**
     * Helper method untuk check jika user account suspended
     * @return true jika status adalah 'suspended'
     */
    public boolean isSuspended() {
        return "suspended".equals(this.status);
    }

    /**
     * Helper method untuk mendapatkan initial dari nama user
     * @return Initial dari nama user (contoh: "John Doe" -> "JD")
     */
    public String getInitials() {
        if (fullName == null || fullName.trim().isEmpty()) {
            return "U"; // Default initial
        }

        String[] nameParts = fullName.split("\\s+");
        StringBuilder initials = new StringBuilder();

        for (String part : nameParts) {
            if (!part.isEmpty()) {
                initials.append(part.charAt(0));
            }
        }

        return initials.toString().toUpperCase();
    }

    /**
     * Helper method untuk format user information sebagai string
     * @return Formatted string dengan informasi user
     */
    public String toDisplayString() {
        return String.format("User{id=%d, username='%s', name='%s', role='%s', status='%s'}",
                userId, username, fullName, role, status);
    }

    /**
     * Validasi data user sebelum disimpan ke database
     * @return true jika data user valid
     * @throws IllegalArgumentException jika data tidak valid
     */
    public boolean validate() {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username tidak boleh kosong");
        }

        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email tidak boleh kosong");
        }

        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama lengkap tidak boleh kosong");
        }

        if (role == null || !isValidRole(role)) {
            throw new IllegalArgumentException("Role tidak valid: " + role);
        }

        if (status == null || !isValidStatus(status)) {
            throw new IllegalArgumentException("Status tidak valid: " + status);
        }

        // Validasi format email sederhana
        if (!email.contains("@")) {
            throw new IllegalArgumentException("Format email tidak valid: " + email);
        }

        return true;
    }

    /**
     * Check jika role valid
     * @param role Role yang akan divalidasi
     * @return true jika role valid
     */
    private boolean isValidRole(String role) {
        return "member".equals(role) || "librarian".equals(role) || "admin".equals(role);
    }

    /**
     * Check jika status valid
     * @param status Status yang akan divalidasi
     * @return true jika status valid
     */
    private boolean isValidStatus(String status) {
        return "active".equals(status) || "inactive".equals(status) || "suspended".equals(status);
    }

    /**
     * Copy data dari user lain (untuk update operations)
     * @param other User source untuk copy data
     */
    public void copyFrom(User other) {
        if (other == null) return;

        if (other.username != null) this.username = other.username;
        if (other.email != null) this.email = other.email;
        if (other.fullName != null) this.fullName = other.fullName;
        if (other.phone != null) this.phone = other.phone;
        if (other.role != null) this.role = other.role;
        if (other.status != null) this.status = other.status;
        if (other.lastLogin != null) this.lastLogin = other.lastLogin;
    }

    @Override
    public String toString() {
        return "User{" +
                "userId=" + userId +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", fullName='" + fullName + '\'' +
                ", phone='" + phone + '\'' +
                ", role='" + role + '\'' +
                ", status='" + status + '\'' +
                ", registrationDate=" + registrationDate +
                ", lastLogin=" + lastLogin +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}