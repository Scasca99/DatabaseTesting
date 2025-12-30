package com.praktikum.database.testing.library.model;

// Import lombok annotations
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// Import untuk BigDecimal (denda) dan Timestamp
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDateTime;

/**
 * Entity class yang merepresentasikan tabel 'borrowings' dalam database
 * Menyimpan informasi tentang peminjaman buku oleh user
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Borrowing {
    // Primary key dari tabel borrowings
    private Integer borrowingId;

    // Foreign key ke tabel users (siapa yang meminjam)
    private Integer userId;

    // Foreign key ke tabel books (buku yang dipinjam)
    private Integer bookId;

    // Tanggal buku dipinjam (auto-generated)
    private Timestamp borrowDate;

    // Tanggal batas pengembalian (harus di-set)
    private Timestamp dueDate;

    // Tanggal buku dikembalikan (null jika belum dikembalikan)
    private Timestamp returnDate;

    // Status peminjaman: borrowed, returned, overdue, lost
    private String status;

    // Jumlah denda yang harus dibayar
    private BigDecimal fineAmount;

    // Flag apakah denda sudah dibayar
    private Boolean finePaid;

    // Catatan tambahan tentang peminjaman
    private String notes;

    // Timestamp ketika record dibuat
    private Timestamp createdAt;

    // Timestamp ketika record terakhir diupdate
    private Timestamp updatedAt;

    /**
     * Custom builder method dengan default values
     */
    public static BorrowingBuilder builder() {
        return new BorrowingBuilder();
    }

    /**
     * Custom builder class dengan default values
     */
    public static class BorrowingBuilder {
        private String status = "borrowed";
        private BigDecimal fineAmount = BigDecimal.ZERO;
        private Boolean finePaid = false;
        private Timestamp borrowDate = Timestamp.valueOf(LocalDateTime.now());

        public BorrowingBuilder status(String status) {
            this.status = status;
            return this;
        }

        public BorrowingBuilder fineAmount(BigDecimal fineAmount) {
            this.fineAmount = fineAmount;
            return this;
        }

        public BorrowingBuilder finePaid(Boolean finePaid) {
            this.finePaid = finePaid;
            return this;
        }

        public BorrowingBuilder borrowDate(Timestamp borrowDate) {
            this.borrowDate = borrowDate;
            return this;
        }

        // Standard builder methods untuk field lainnya
        private Integer borrowingId;
        private Integer userId;
        private Integer bookId;
        private Timestamp dueDate;
        private Timestamp returnDate;
        private String notes;
        private Timestamp createdAt;
        private Timestamp updatedAt;

        public BorrowingBuilder borrowingId(Integer borrowingId) {
            this.borrowingId = borrowingId;
            return this;
        }

        public BorrowingBuilder userId(Integer userId) {
            this.userId = userId;
            return this;
        }

        public BorrowingBuilder bookId(Integer bookId) {
            this.bookId = bookId;
            return this;
        }

        public BorrowingBuilder dueDate(Timestamp dueDate) {
            this.dueDate = dueDate;
            return this;
        }

        public BorrowingBuilder returnDate(Timestamp returnDate) {
            this.returnDate = returnDate;
            return this;
        }

        public BorrowingBuilder notes(String notes) {
            this.notes = notes;
            return this;
        }

        public BorrowingBuilder createdAt(Timestamp createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public BorrowingBuilder updatedAt(Timestamp updatedAt) {
            this.updatedAt = updatedAt;
            return this;
        }

        public Borrowing build() {
            return new Borrowing(borrowingId, userId, bookId, borrowDate, dueDate,
                    returnDate, status, fineAmount, finePaid, notes, createdAt, updatedAt);
        }
    }

    /**
     * Helper method untuk check jika buku sudah dikembalikan
     * @return true jika returnDate tidak null
     */
    public boolean isReturned() {
        return this.returnDate != null;
    }

    /**
     * Helper method untuk check jika buku belum dikembalikan
     * @return true jika returnDate null
     */
    public boolean isNotReturned() {
        return this.returnDate == null;
    }

    /**
     * Helper method untuk check jika peminjaman overdue
     * @return true jika dueDate sudah lewat dan buku belum dikembalikan
     */
    public boolean isOverdue() {
        if (isReturned()) {
            return false; // Sudah dikembalikan, tidak bisa overdue
        }

        if (this.dueDate == null) {
            return false; // Tidak ada due date
        }

        Timestamp now = new Timestamp(System.currentTimeMillis());
        return this.dueDate.before(now);
    }

    /**
     * Helper method untuk check jika peminjaman aktif (dipinjam dan belum overdue)
     * @return true jika status borrowed dan tidak overdue
     */
    public boolean isActive() {
        return "borrowed".equals(this.status) && !isOverdue();
    }

    /**
     * Helper method untuk check jika denda sudah dibayar
     * @return true jika finePaid true
     */
    public boolean isFinePaid() {
        return Boolean.TRUE.equals(this.finePaid);
    }

    /**
     * Helper method untuk check jika ada denda yang belum dibayar
     * @return true jika ada denda dan belum dibayar
     */
    public boolean hasUnpaidFine() {
        return (this.fineAmount != null &&
                this.fineAmount.compareTo(BigDecimal.ZERO) > 0 &&
                !isFinePaid());
    }

    /**
     * Helper method untuk menghitung hari keterlambatan
     * @return Jumlah hari keterlambatan, 0 jika tidak terlambat
     */
    public long getOverdueDays() {
        if (!isOverdue()) {
            return 0;
        }

        Timestamp now = new Timestamp(System.currentTimeMillis());
        long diffInMillis = now.getTime() - this.dueDate.getTime();
        return diffInMillis / (1000 * 60 * 60 * 24); // Convert to days
    }

    /**
     * Helper method untuk menghitung sisa hari sebelum due date
     * @return Jumlah hari tersisa sebelum due date, negatif jika sudah lewat
     */
    public long getDaysUntilDue() {
        if (this.dueDate == null) {
            return 0;
        }

        Timestamp now = new Timestamp(System.currentTimeMillis());
        long diffInMillis = this.dueDate.getTime() - now.getTime();
        return diffInMillis / (1000 * 60 * 60 * 24); // Convert to days
    }

    /**
     * Helper method untuk menghitung lama peminjaman (dalam hari)
     * @return Jumlah hari dari borrow date sampai return date (atau sekarang jika belum dikembalikan)
     */
    public long getBorrowingDurationDays() {
        if (this.borrowDate == null) {
            return 0;
        }

        Timestamp endDate = this.returnDate != null ? this.returnDate : new Timestamp(System.currentTimeMillis());
        long diffInMillis = endDate.getTime() - this.borrowDate.getTime();
        return diffInMillis / (1000 * 60 * 60 * 24); // Convert to days
    }

    /**
     * Helper method untuk menandai buku sebagai dikembalikan
     * @param returnDate Tanggal pengembalian
     */
    public void markAsReturned(Timestamp returnDate) {
        this.returnDate = returnDate;
        this.status = "returned";
        this.updatedAt = new Timestamp(System.currentTimeMillis());
    }

    /**
     * Helper method untuk menandai buku sebagai overdue
     */
    public void markAsOverdue() {
        if (isNotReturned() && isOverdue()) {
            this.status = "overdue";
            this.updatedAt = new Timestamp(System.currentTimeMillis());
        }
    }

    /**
     * Helper method untuk menandai buku sebagai hilang
     */
    public void markAsLost() {
        this.status = "lost";
        this.updatedAt = new Timestamp(System.currentTimeMillis());
    }

    /**
     * Helper method untuk menandai denda sebagai sudah dibayar
     */
    public void markFineAsPaid() {
        this.finePaid = true;
        this.updatedAt = new Timestamp(System.currentTimeMillis());
    }

    /**
     * Helper method untuk menghitung denda berdasarkan hari keterlambatan
     * @param finePerDay Denda per hari
     * @return Total denda yang harus dibayar
     */
    public BigDecimal calculateFine(BigDecimal finePerDay) {
        if (!isOverdue() || isReturned()) {
            return BigDecimal.ZERO;
        }

        long overdueDays = getOverdueDays();
        if (overdueDays <= 0) {
            return BigDecimal.ZERO;
        }

        return finePerDay.multiply(BigDecimal.valueOf(overdueDays));
    }

    /**
     * Helper method untuk update denda
     * @param finePerDay Denda per hari
     */
    public void updateFine(BigDecimal finePerDay) {
        if (isOverdue() && !isReturned()) {
            this.fineAmount = calculateFine(finePerDay);
            this.updatedAt = new Timestamp(System.currentTimeMillis());
        }
    }

    /**
     * Helper method untuk check jika peminjaman valid
     * @return true jika data peminjaman valid
     */
    public boolean isValid() {
        return this.userId != null &&
                this.bookId != null &&
                this.dueDate != null &&
                this.borrowDate != null;
    }

    /**
     * Helper method untuk validasi data peminjaman sebelum disimpan
     * @return true jika data valid
     * @throws IllegalArgumentException jika data tidak valid
     */
    public boolean validate() {
        if (userId == null) {
            throw new IllegalArgumentException("User ID tidak boleh kosong");
        }

        if (bookId == null) {
            throw new IllegalArgumentException("Book ID tidak boleh kosong");
        }

        if (dueDate == null) {
            throw new IllegalArgumentException("Due date tidak boleh kosong");
        }

        if (borrowDate != null && dueDate != null && dueDate.before(borrowDate)) {
            throw new IllegalArgumentException("Due date tidak boleh sebelum borrow date");
        }

        if (returnDate != null && borrowDate != null && returnDate.before(borrowDate)) {
            throw new IllegalArgumentException("Return date tidak boleh sebelum borrow date");
        }

        if (status != null && !isValidStatus(status)) {
            throw new IllegalArgumentException("Status tidak valid: " + status);
        }

        if (fineAmount != null && fineAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Fine amount tidak boleh negatif");
        }

        return true;
    }

    /**
     * Check jika status valid
     * @param status Status yang akan divalidasi
     * @return true jika status valid
     */
    private boolean isValidStatus(String status) {
        return "borrowed".equals(status) ||
                "returned".equals(status) ||
                "overdue".equals(status) ||
                "lost".equals(status);
    }

    /**
     * Helper method untuk mendapatkan status description
     * @return Deskripsi status dalam bahasa Indonesia
     */
    public String getStatusDescription() {
        switch (this.status) {
            case "borrowed":
                return "Sedang Dipinjam";
            case "returned":
                return "Sudah Dikembalikan";
            case "overdue":
                return "Terlambat (" + getOverdueDays() + " hari)";
            case "lost":
                return "Buku Hilang";
            default:
                return "Status Tidak Dikenal";
        }
    }

    /**
     * Helper method untuk format informasi peminjaman
     * @return String yang diformat dengan informasi peminjaman
     */
    public String toDisplayString() {
        return String.format("Peminjaman{id=%d, user=%d, book=%d, status='%s', due=%s}",
                borrowingId, userId, bookId, getStatusDescription(),
                dueDate != null ? dueDate.toString() : "null");
    }

    /**
     * Copy data dari borrowing lain (untuk update operations)
     * @param other Borrowing source untuk copy data
     */
    public void copyFrom(Borrowing other) {
        if (other == null) return;

        if (other.userId != null) this.userId = other.userId;
        if (other.bookId != null) this.bookId = other.bookId;
        if (other.borrowDate != null) this.borrowDate = other.borrowDate;
        if (other.dueDate != null) this.dueDate = other.dueDate;
        if (other.returnDate != null) this.returnDate = other.returnDate;
        if (other.status != null) this.status = other.status;
        if (other.fineAmount != null) this.fineAmount = other.fineAmount;
        if (other.finePaid != null) this.finePaid = other.finePaid;
        if (other.notes != null) this.notes = other.notes;
    }

    /**
     * Helper method untuk check jika peminjaman bisa diperpanjang
     * @param maxExtensions Maksimal perpanjangan yang diizinkan
     * @param currentExtensions Jumlah perpanjangan saat ini
     * @return true jika bisa diperpanjang
     */
    public boolean canBeExtended(int maxExtensions, int currentExtensions) {
        return isActive() &&
                !isOverdue() &&
                currentExtensions < maxExtensions;
    }

    /**
     * Helper method untuk memperpanjang due date
     * @param extensionDays Jumlah hari perpanjangan
     * @return true jika berhasil diperpanjang
     */
    public boolean extendDueDate(int extensionDays) {
        if (this.dueDate == null || extensionDays <= 0) {
            return false;
        }

        LocalDateTime newDueDate = this.dueDate.toLocalDateTime().plusDays(extensionDays);
        this.dueDate = Timestamp.valueOf(newDueDate);
        this.updatedAt = new Timestamp(System.currentTimeMillis());

        return true;
    }

    @Override
    public String toString() {
        return "Borrowing{" +
                "borrowingId=" + borrowingId +
                ", userId=" + userId +
                ", bookId=" + bookId +
                ", borrowDate=" + borrowDate +
                ", dueDate=" + dueDate +
                ", returnDate=" + returnDate +
                ", status='" + status + '\'' +
                ", fineAmount=" + fineAmount +
                ", finePaid=" + finePaid +
                ", notes='" + notes + '\'' +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}