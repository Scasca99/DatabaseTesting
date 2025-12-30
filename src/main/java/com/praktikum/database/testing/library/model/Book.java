package com.praktikum.database.testing.library.model;

// Import lombok annotations
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// Import untuk BigDecimal (harga) dan Timestamp
import java.math.BigDecimal;
import java.sql.Timestamp;

/**
 * Entity class yang merepresentasikan tabel 'books' dalam database
 * Menyimpan informasi tentang buku yang ada di perpustakaan
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Book {
    // Primary key dari tabel books
    private Integer bookId;

    // ISBN unik untuk identifikasi buku
    private String isbn;

    // Judul buku
    private String title;

    // Foreign key ke tabel authors
    private Integer authorId;

    // Foreign key ke tabel publishers (bisa null)
    private Integer publisherId;

    // Foreign key ke tabel categories (bisa null)
    private Integer categoryId;

    // Tahun publikasi buku
    private Integer publicationYear;

    // Jumlah halaman buku
    private Integer pages;

    // Bahasa buku (default: Indonesian)
    private String language;

    // Deskripsi atau sinopsis buku
    private String description;

    // Total jumlah kopi buku yang dimiliki
    private Integer totalCopies;

    // Jumlah kopi yang tersedia untuk dipinjam
    private Integer availableCopies;

    // Harga buku (optional)
    private BigDecimal price;

    // Lokasi fisik buku di perpustakaan
    private String location;

    // Status buku: available, unavailable, maintenance
    private String status;

    // Timestamp ketika record dibuat
    private Timestamp createdAt;

    // Timestamp ketika record terakhir diupdate
    private Timestamp updatedAt;

    /**
     * Custom builder method dengan default values
     */
    public static BookBuilder builder() {
        return new BookBuilder();
    }

    /**
     * Custom builder class dengan default values
     */
    public static class BookBuilder {
        private String language = "Indonesian";
        private String status = "available";
        private Integer totalCopies = 1;
        private Integer availableCopies = 1;

        public BookBuilder language(String language) {
            this.language = language;
            return this;
        }

        public BookBuilder status(String status) {
            this.status = status;
            return this;
        }

        public BookBuilder totalCopies(Integer totalCopies) {
            this.totalCopies = totalCopies;
            return this;
        }

        public BookBuilder availableCopies(Integer availableCopies) {
            this.availableCopies = availableCopies;
            return this;
        }

        // Standard builder methods untuk field lainnya
        private Integer bookId;
        private String isbn;
        private String title;
        private Integer authorId;
        private Integer publisherId;
        private Integer categoryId;
        private Integer publicationYear;
        private Integer pages;
        private String description;
        private BigDecimal price;
        private String location;
        private Timestamp createdAt;
        private Timestamp updatedAt;

        public BookBuilder bookId(Integer bookId) {
            this.bookId = bookId;
            return this;
        }

        public BookBuilder isbn(String isbn) {
            this.isbn = isbn;
            return this;
        }

        public BookBuilder title(String title) {
            this.title = title;
            return this;
        }

        public BookBuilder authorId(Integer authorId) {
            this.authorId = authorId;
            return this;
        }

        public BookBuilder publisherId(Integer publisherId) {
            this.publisherId = publisherId;
            return this;
        }

        public BookBuilder categoryId(Integer categoryId) {
            this.categoryId = categoryId;
            return this;
        }

        public BookBuilder publicationYear(Integer publicationYear) {
            this.publicationYear = publicationYear;
            return this;
        }

        public BookBuilder pages(Integer pages) {
            this.pages = pages;
            return this;
        }

        public BookBuilder description(String description) {
            this.description = description;
            return this;
        }

        public BookBuilder price(BigDecimal price) {
            this.price = price;
            return this;
        }

        public BookBuilder location(String location) {
            this.location = location;
            return this;
        }

        public BookBuilder createdAt(Timestamp createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public BookBuilder updatedAt(Timestamp updatedAt) {
            this.updatedAt = updatedAt;
            return this;
        }

        public Book build() {
            // Ensure available copies tidak melebihi total copies
            if (availableCopies > totalCopies) {
                availableCopies = totalCopies;
            }

            return new Book(bookId, isbn, title, authorId, publisherId, categoryId,
                    publicationYear, pages, language, description, totalCopies,
                    availableCopies, price, location, status, createdAt, updatedAt);
        }
    }

    /**
     * Helper method untuk check jika buku available untuk dipinjam
     * @return true jika available_copies > 0 dan status available
     */
    public boolean isAvailable() {
        return "available".equals(this.status) &&
                this.availableCopies != null &&
                this.availableCopies > 0;
    }

    /**
     * Helper method untuk check jika buku unavailable
     * @return true jika status unavailable atau available_copies = 0
     */
    public boolean isUnavailable() {
        return "unavailable".equals(this.status) ||
                (this.availableCopies != null && this.availableCopies <= 0);
    }

    /**
     * Helper method untuk check jika buku dalam maintenance
     * @return true jika status maintenance
     */
    public boolean isUnderMaintenance() {
        return "maintenance".equals(this.status);
    }

    /**
     * Helper method untuk decrease available copies (saat buku dipinjam)
     * @return true jika berhasil decrease, false jika tidak ada copies tersedia
     */
    public boolean borrowCopy() {
        if (this.availableCopies != null && this.availableCopies > 0) {
            this.availableCopies--;
            return true;
        }
        return false;
    }

    /**
     * Helper method untuk increase available copies (saat buku dikembalikan)
     * @return true jika berhasil increase, false jika sudah mencapai total copies
     */
    public boolean returnCopy() {
        if (this.availableCopies != null &&
                this.totalCopies != null &&
                this.availableCopies < this.totalCopies) {
            this.availableCopies++;
            return true;
        }
        return false;
    }

    /**
     * Helper method untuk mendapatkan persentase ketersediaan buku
     * @return Persentase available copies dari total copies (0-100)
     */
    public double getAvailabilityPercentage() {
        if (this.totalCopies == null || this.totalCopies == 0) {
            return 0.0;
        }
        if (this.availableCopies == null) {
            return 0.0;
        }
        return (this.availableCopies * 100.0) / this.totalCopies;
    }

    /**
     * Helper method untuk check jika buku sudah lama (lebih dari 10 tahun)
     * @return true jika publication year lebih dari 10 tahun yang lalu
     */
    public boolean isOldBook() {
        if (this.publicationYear == null) {
            return false;
        }
        int currentYear = java.time.Year.now().getValue();
        return (currentYear - this.publicationYear) > 10;
    }

    /**
     * Helper method untuk check jika buku baru (kurang dari 2 tahun)
     * @return true jika publication year kurang dari 2 tahun yang lalu
     */
    public boolean isNewBook() {
        if (this.publicationYear == null) {
            return false;
        }
        int currentYear = java.time.Year.now().getValue();
        return (currentYear - this.publicationYear) <= 2;
    }

    /**
     * Helper method untuk format harga buku ke format Rupiah
     * @return String harga dalam format Rupiah (contoh: "Rp 75.000,00")
     */
    public String getFormattedPrice() {
        if (this.price == null) {
            return "Rp 0";
        }

        // Format ke Rupiah
        java.text.NumberFormat formatter = java.text.NumberFormat.getCurrencyInstance(new java.util.Locale("id", "ID"));
        return formatter.format(this.price.doubleValue());
    }

    /**
     * Helper method untuk mendapatkan excerpt dari description
     * @param maxLength Panjang maksimum excerpt
     * @return Excerpt description dengan panjang maksimum yang ditentukan
     */
    public String getDescriptionExcerpt(int maxLength) {
        if (this.description == null || this.description.trim().isEmpty()) {
            return "Tidak ada deskripsi";
        }

        if (this.description.length() <= maxLength) {
            return this.description;
        }

        return this.description.substring(0, maxLength) + "...";
    }

    /**
     * Helper method untuk validasi data buku sebelum disimpan
     * @return true jika data valid
     * @throws IllegalArgumentException jika data tidak valid
     */
    public boolean validate() {
        if (isbn == null || isbn.trim().isEmpty()) {
            throw new IllegalArgumentException("ISBN tidak boleh kosong");
        }

        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Judul buku tidak boleh kosong");
        }

        if (authorId == null) {
            throw new IllegalArgumentException("Author ID tidak boleh kosong");
        }

        if (publicationYear != null) {
            int currentYear = java.time.Year.now().getValue();
            if (publicationYear < 1000 || publicationYear > currentYear + 1) {
                throw new IllegalArgumentException("Tahun publikasi tidak valid: " + publicationYear);
            }
        }

        if (pages != null && pages <= 0) {
            throw new IllegalArgumentException("Jumlah halaman harus lebih dari 0");
        }

        if (totalCopies != null && totalCopies < 0) {
            throw new IllegalArgumentException("Total copies tidak boleh negatif");
        }

        if (availableCopies != null && availableCopies < 0) {
            throw new IllegalArgumentException("Available copies tidak boleh negatif");
        }

        if (totalCopies != null && availableCopies != null && availableCopies > totalCopies) {
            throw new IllegalArgumentException("Available copies tidak boleh lebih dari total copies");
        }

        if (price != null && price.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Harga tidak boleh negatif");
        }

        if (status != null && !isValidStatus(status)) {
            throw new IllegalArgumentException("Status tidak valid: " + status);
        }

        return true;
    }

    /**
     * Check jika status valid
     * @param status Status yang akan divalidasi
     * @return true jika status valid
     */
    private boolean isValidStatus(String status) {
        return "available".equals(status) ||
                "unavailable".equals(status) ||
                "maintenance".equals(status);
    }

    /**
     * Copy data dari buku lain (untuk update operations)
     * @param other Book source untuk copy data
     */
    public void copyFrom(Book other) {
        if (other == null) return;

        if (other.isbn != null) this.isbn = other.isbn;
        if (other.title != null) this.title = other.title;
        if (other.authorId != null) this.authorId = other.authorId;
        if (other.publisherId != null) this.publisherId = other.publisherId;
        if (other.categoryId != null) this.categoryId = other.categoryId;
        if (other.publicationYear != null) this.publicationYear = other.publicationYear;
        if (other.pages != null) this.pages = other.pages;
        if (other.language != null) this.language = other.language;
        if (other.description != null) this.description = other.description;
        if (other.totalCopies != null) this.totalCopies = other.totalCopies;
        if (other.availableCopies != null) this.availableCopies = other.availableCopies;
        if (other.price != null) this.price = other.price;
        if (other.location != null) this.location = other.location;
        if (other.status != null) this.status = other.status;
    }

    /**
     * Update available copies dengan validasi
     * @param newAvailableCopies Jumlah available copies baru
     * @return true jika update berhasil
     * @throws IllegalArgumentException jika jumlah tidak valid
     */
    public boolean setAvailableCopiesWithValidation(Integer newAvailableCopies) {
        if (newAvailableCopies == null) {
            throw new IllegalArgumentException("Available copies tidak boleh null");
        }

        if (newAvailableCopies < 0) {
            throw new IllegalArgumentException("Available copies tidak boleh negatif");
        }

        if (this.totalCopies != null && newAvailableCopies > this.totalCopies) {
            throw new IllegalArgumentException("Available copies tidak boleh lebih dari total copies");
        }

        this.availableCopies = newAvailableCopies;
        return true;
    }

    @Override
    public String toString() {
        return "Book{" +
                "bookId=" + bookId +
                ", isbn='" + isbn + '\'' +
                ", title='" + title + '\'' +
                ", authorId=" + authorId +
                ", publisherId=" + publisherId +
                ", categoryId=" + categoryId +
                ", publicationYear=" + publicationYear +
                ", pages=" + pages +
                ", language='" + language + '\'' +
                ", description='" + (description != null ?
                (description.length() > 50 ? description.substring(0, 50) + "..." : description) : "null") + '\'' +
                ", totalCopies=" + totalCopies +
                ", availableCopies=" + availableCopies +
                ", price=" + price +
                ", location='" + location + '\'' +
                ", status='" + status + '\'' +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}