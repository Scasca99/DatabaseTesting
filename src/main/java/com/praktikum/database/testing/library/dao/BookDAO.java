package com.praktikum.database.testing.library.dao;

// Import classes untuk database operations dan model
import com.praktikum.database.testing.library.config.DatabaseConfig;
import com.praktikum.database.testing.library.model.Book;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object (DAO) class untuk entity Book
 * Menangani semua operasi CRUD untuk tabel books
 */
public class BookDAO {

    /**
     * CREATE - Insert book baru ke database
     * @param book Book object yang akan dibuat
     * @return Book object yang sudah dibuat dengan generated ID
     * @throws SQLException jika operasi database gagal
     */
    public Book create(Book book) throws SQLException {
        // SQL query dengan banyak parameters untuk book data
        String sql = "INSERT INTO books (isbn, title, author_id, publisher_id, category_id, " +
                "publication_year, pages, language, description, total_copies, " +
                "available_copies, price, location, status) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) " +
                "RETURNING book_id, created_at, updated_at";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            // Set semua parameter values
            pstmt.setString(1, book.getIsbn());
            pstmt.setString(2, book.getTitle());
            pstmt.setInt(3, book.getAuthorId());

            // Handle nullable fields dengan setObject
            pstmt.setObject(4, book.getPublisherId());
            pstmt.setObject(5, book.getCategoryId());
            pstmt.setObject(6, book.getPublicationYear());
            pstmt.setObject(7, book.getPages());
            pstmt.setString(8, book.getLanguage());
            pstmt.setString(9, book.getDescription());
            pstmt.setInt(10, book.getTotalCopies());
            pstmt.setInt(11, book.getAvailableCopies());
            pstmt.setBigDecimal(12, book.getPrice());
            pstmt.setString(13, book.getLocation());

            // Gunakan default value jika status null
            pstmt.setString(14, book.getStatus() != null ? book.getStatus() : "available");

            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                // Set generated values
                book.setBookId(rs.getInt("book_id"));
                book.setCreatedAt(rs.getTimestamp("created_at"));
                book.setUpdatedAt(rs.getTimestamp("updated_at"));
            }

            return book;
        }
    }

    /**
     * READ - Mencari book berdasarkan ID
     * @param bookId ID book yang dicari
     * @return Optional containing Book jika ditemukan
     * @throws SQLException jika operasi database gagal
     */
    public Optional<Book> findById(Integer bookId) throws SQLException {
        String sql = "SELECT * FROM books WHERE book_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, bookId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return Optional.of(mapResultSetToBook(rs));
            }

            return Optional.empty();
        }
    }

    /**
     * READ - Mencari book berdasarkan ISBN
     * @param isbn ISBN book yang dicari
     * @return Optional containing Book jika ditemukan
     * @throws SQLException jika operasi database gagal
     */
    public Optional<Book> findByIsbn(String isbn) throws SQLException {
        String sql = "SELECT * FROM books WHERE isbn = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, isbn);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return Optional.of(mapResultSetToBook(rs));
            }

            return Optional.empty();
        }
    }

    /**
     * READ - Mendapatkan semua books dari database
     * @return List of semua books
     * @throws SQLException jika operasi database gagal
     */
    public List<Book> findAll() throws SQLException {
        String sql = "SELECT * FROM books ORDER BY book_id";
        List<Book> books = new ArrayList<>();

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                books.add(mapResultSetToBook(rs));
            }
        }

        return books;
    }

    /**
     * READ - Mendapatkan books by author
     * @param authorId ID author
     * @return List of books oleh author tertentu
     * @throws SQLException jika operasi database gagal
     */
    public List<Book> findByAuthor(Integer authorId) throws SQLException {
        String sql = "SELECT * FROM books WHERE author_id = ? ORDER BY title";
        List<Book> books = new ArrayList<>();

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, authorId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                books.add(mapResultSetToBook(rs));
            }
        }

        return books;
    }

    /**
     * READ - Mendapatkan books by category
     * @param categoryId ID category
     * @return List of books dalam category tertentu
     * @throws SQLException jika operasi database gagal
     */
    public List<Book> findByCategory(Integer categoryId) throws SQLException {
        String sql = "SELECT * FROM books WHERE category_id = ? ORDER BY title";
        List<Book> books = new ArrayList<>();

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, categoryId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                books.add(mapResultSetToBook(rs));
            }
        }

        return books;
    }

    /**
     * READ - Mendapatkan books by publisher
     * @param publisherId ID publisher
     * @return List of books oleh publisher tertentu
     * @throws SQLException jika operasi database gagal
     */
    public List<Book> findByPublisher(Integer publisherId) throws SQLException {
        String sql = "SELECT * FROM books WHERE publisher_id = ? ORDER BY title";
        List<Book> books = new ArrayList<>();

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, publisherId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                books.add(mapResultSetToBook(rs));
            }
        }

        return books;
    }

    /**
     * READ - Mendapatkan books by status
     * @param status Status buku (available, unavailable, maintenance)
     * @return List of books dengan status tertentu
     * @throws SQLException jika operasi database gagal
     */
    public List<Book> findByStatus(String status) throws SQLException {
        String sql = "SELECT * FROM books WHERE status = ? ORDER BY title";
        List<Book> books = new ArrayList<>();

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, status);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                books.add(mapResultSetToBook(rs));
            }
        }

        return books;
    }

    /**
     * UPDATE - Update book data
     * @param book Book object dengan data yang di-update
     * @return true jika update berhasil
     * @throws SQLException jika operasi database gagal
     */
    public boolean update(Book book) throws SQLException {
        String sql = "UPDATE books SET isbn = ?, title = ?, author_id = ?, publisher_id = ?, " +
                "category_id = ?, publication_year = ?, pages = ?, language = ?, " +
                "description = ?, total_copies = ?, available_copies = ?, price = ?, " +
                "location = ?, status = ? WHERE book_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, book.getIsbn());
            pstmt.setString(2, book.getTitle());
            pstmt.setInt(3, book.getAuthorId());
            pstmt.setObject(4, book.getPublisherId());
            pstmt.setObject(5, book.getCategoryId());
            pstmt.setObject(6, book.getPublicationYear());
            pstmt.setObject(7, book.getPages());
            pstmt.setString(8, book.getLanguage());
            pstmt.setString(9, book.getDescription());
            pstmt.setInt(10, book.getTotalCopies());
            pstmt.setInt(11, book.getAvailableCopies());
            pstmt.setBigDecimal(12, book.getPrice());
            pstmt.setString(13, book.getLocation());
            pstmt.setString(14, book.getStatus());
            pstmt.setInt(15, book.getBookId());

            return pstmt.executeUpdate() > 0;
        }
    }

    /**
     * UPDATE - Update available copies untuk book
     * @param bookId ID book yang akan di-update
     * @param newAvailableCopies jumlah available copies baru
     * @return true jika update berhasil
     * @throws SQLException jika operasi database gagal
     */
    public boolean updateAvailableCopies(Integer bookId, Integer newAvailableCopies) throws SQLException {
        String sql = "UPDATE books SET available_copies = ? WHERE book_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, newAvailableCopies);
            pstmt.setInt(2, bookId);

            return pstmt.executeUpdate() > 0;
        }
    }

    /**
     * UPDATE - Decrease available copies (untuk peminjaman)
     * Hanya decrease jika available_copies > 0
     * @param bookId ID book yang akan di-decrease copies-nya
     * @return true jika decrease berhasil
     * @throws SQLException jika operasi database gagal
     */
    public boolean decreaseAvailableCopies(Integer bookId) throws SQLException {
        String sql = "UPDATE books SET available_copies = available_copies - 1 " +
                "WHERE book_id = ? AND available_copies > 0";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, bookId);
            return pstmt.executeUpdate() > 0;
        }
    }

    /**
     * UPDATE - Increase available copies (untuk pengembalian)
     * Hanya increase jika available_copies < total_copies
     * @param bookId ID book yang akan di-increase copies-nya
     * @return true jika increase berhasil
     * @throws SQLException jika operasi database gagal
     */
    public boolean increaseAvailableCopies(Integer bookId) throws SQLException {
        String sql = "UPDATE books SET available_copies = available_copies + 1 " +
                "WHERE book_id = ? AND available_copies < total_copies";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, bookId);
            return pstmt.executeUpdate() > 0;
        }
    }

    /**
     * UPDATE - Update status book
     * @param bookId ID book yang akan di-update
     * @param newStatus Status baru (available, unavailable, maintenance)
     * @return true jika update berhasil
     * @throws SQLException jika operasi database gagal
     */
    public boolean updateStatus(Integer bookId, String newStatus) throws SQLException {
        String sql = "UPDATE books SET status = ? WHERE book_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, newStatus);
            pstmt.setInt(2, bookId);

            return pstmt.executeUpdate() > 0;
        }
    }

    /**
     * UPDATE - Update location book
     * @param bookId ID book yang akan di-update
     * @param newLocation Lokasi baru
     * @return true jika update berhasil
     * @throws SQLException jika operasi database gagal
     */
    public boolean updateLocation(Integer bookId, String newLocation) throws SQLException {
        String sql = "UPDATE books SET location = ? WHERE book_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, newLocation);
            pstmt.setInt(2, bookId);

            return pstmt.executeUpdate() > 0;
        }
    }

    /**
     * DELETE - Menghapus book berdasarkan ID
     * @param bookId ID book yang akan dihapus
     * @return true jika delete berhasil
     * @throws SQLException jika operasi database gagal
     */
    public boolean delete(Integer bookId) throws SQLException {
        String sql = "DELETE FROM books WHERE book_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, bookId);
            return pstmt.executeUpdate() > 0;
        }
    }

    /**
     * SEARCH - Mencari books berdasarkan title (case-insensitive)
     * @param title Keyword untuk search
     * @return List of books yang match search criteria
     * @throws SQLException jika operasi database gagal
     */
    public List<Book> searchByTitle(String title) throws SQLException {
        String sql = "SELECT * FROM books WHERE LOWER(title) LIKE LOWER(?) ORDER BY title";
        List<Book> books = new ArrayList<>();

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            // Use wildcard untuk partial matching
            pstmt.setString(1, "%" + title + "%");
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                books.add(mapResultSetToBook(rs));
            }
        }

        return books;
    }

    /**
     * SEARCH - Mencari books berdasarkan description (case-insensitive)
     * @param description Keyword untuk search
     * @return List of books yang match search criteria
     * @throws SQLException jika operasi database gagal
     */
    public List<Book> searchByDescription(String description) throws SQLException {
        String sql = "SELECT * FROM books WHERE LOWER(description) LIKE LOWER(?) ORDER BY title";
        List<Book> books = new ArrayList<>();

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, "%" + description + "%");
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                books.add(mapResultSetToBook(rs));
            }
        }

        return books;
    }

    /**
     * FIND - Mencari available books (available_copies > 0)
     * @return List of available books
     * @throws SQLException jika operasi database gagal
     */
    public List<Book> findAvailableBooks() throws SQLException {
        String sql = "SELECT * FROM books WHERE available_copies > 0 ORDER BY title";
        List<Book> books = new ArrayList<>();

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                books.add(mapResultSetToBook(rs));
            }
        }

        return books;
    }

    /**
     * FIND - Mencari unavailable books (available_copies = 0 atau status unavailable)
     * @return List of unavailable books
     * @throws SQLException jika operasi database gagal
     */
    public List<Book> findUnavailableBooks() throws SQLException {
        String sql = "SELECT * FROM books WHERE available_copies = 0 OR status = 'unavailable' ORDER BY title";
        List<Book> books = new ArrayList<>();

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                books.add(mapResultSetToBook(rs));
            }
        }

        return books;
    }

    /**
     * FIND - Mencari books dengan publication year tertentu
     * @param year Tahun publikasi
     * @return List of books dengan tahun publikasi tertentu
     * @throws SQLException jika operasi database gagal
     */
    public List<Book> findByPublicationYear(Integer year) throws SQLException {
        String sql = "SELECT * FROM books WHERE publication_year = ? ORDER BY title";
        List<Book> books = new ArrayList<>();

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, year);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                books.add(mapResultSetToBook(rs));
            }
        }

        return books;
    }

    /**
     * FIND - Mencari books dalam range publication year
     * @param startYear Tahun mulai
     * @param endYear Tahun akhir
     * @return List of books dalam range tahun
     * @throws SQLException jika operasi database gagal
     */
    public List<Book> findByPublicationYearRange(Integer startYear, Integer endYear) throws SQLException {
        String sql = "SELECT * FROM books WHERE publication_year BETWEEN ? AND ? ORDER BY publication_year, title";
        List<Book> books = new ArrayList<>();

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, startYear);
            pstmt.setInt(2, endYear);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                books.add(mapResultSetToBook(rs));
            }
        }

        return books;
    }

    /**
     * COUNT - Menghitung total jumlah books
     * @return jumlah total books
     * @throws SQLException jika operasi database gagal
     */
    public int countAll() throws SQLException {
        String sql = "SELECT COUNT(*) FROM books";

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
     * COUNT - Menghitung jumlah available books
     * @return jumlah available books
     * @throws SQLException jika operasi database gagal
     */
    public int countAvailableBooks() throws SQLException {
        String sql = "SELECT COUNT(*) FROM books WHERE available_copies > 0";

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
     * COUNT - Menghitung jumlah books by author
     * @param authorId ID author
     * @return jumlah books oleh author tertentu
     * @throws SQLException jika operasi database gagal
     */
    public int countByAuthor(Integer authorId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM books WHERE author_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, authorId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        }
    }

    /**
     * COUNT - Menghitung jumlah books by category
     * @param categoryId ID category
     * @return jumlah books dalam category tertentu
     * @throws SQLException jika operasi database gagal
     */
    public int countByCategory(Integer categoryId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM books WHERE category_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, categoryId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        }
    }

    /**
     * COUNT - Menghitung jumlah books by status
     * @param status Status buku
     * @return jumlah books dengan status tertentu
     * @throws SQLException jika operasi database gagal
     */
    public int countByStatus(String status) throws SQLException {
        String sql = "SELECT COUNT(*) FROM books WHERE status = ?";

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
     * CHECK - Memeriksa apakah ISBN sudah ada
     * @param isbn ISBN yang akan dicek
     * @return true jika ISBN sudah ada
     * @throws SQLException jika operasi database gagal
     */
    public boolean isbnExists(String isbn) throws SQLException {
        String sql = "SELECT COUNT(*) FROM books WHERE isbn = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, isbn);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            return false;
        }
    }

    /**
     * CHECK - Memeriksa apakah book bisa dipinjam (available)
     * @param bookId ID book
     * @return true jika book available untuk dipinjam
     * @throws SQLException jika operasi database gagal
     */
    public boolean isBookAvailable(Integer bookId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM books WHERE book_id = ? AND available_copies > 0 AND status = 'available'";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, bookId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            return false;
        }
    }

    /**
     * BATCH INSERT - Insert multiple books sekaligus
     * @param books List of books yang akan di-insert
     * @return List of books yang sudah di-insert (dengan generated IDs)
     * @throws SQLException jika operasi database gagal
     */
    public List<Book> createBatch(List<Book> books) throws SQLException {
        String sql = "INSERT INTO books (isbn, title, author_id, publisher_id, category_id, " +
                "publication_year, pages, language, description, total_copies, " +
                "available_copies, price, location, status) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            for (Book book : books) {
                pstmt.setString(1, book.getIsbn());
                pstmt.setString(2, book.getTitle());
                pstmt.setInt(3, book.getAuthorId());
                pstmt.setObject(4, book.getPublisherId());
                pstmt.setObject(5, book.getCategoryId());
                pstmt.setObject(6, book.getPublicationYear());
                pstmt.setObject(7, book.getPages());
                pstmt.setString(8, book.getLanguage());
                pstmt.setString(9, book.getDescription());
                pstmt.setInt(10, book.getTotalCopies());
                pstmt.setInt(11, book.getAvailableCopies());
                pstmt.setBigDecimal(12, book.getPrice());
                pstmt.setString(13, book.getLocation());
                pstmt.setString(14, book.getStatus() != null ? book.getStatus() : "available");
                pstmt.addBatch();
            }

            // Execute batch
            pstmt.executeBatch();

            // Get generated keys
            ResultSet rs = pstmt.getGeneratedKeys();
            int index = 0;

            while (rs.next()) {
                books.get(index).setBookId(rs.getInt(1));
                index++;
            }

            return books;
        }
    }

    /**
     * Get books dengan pagination
     * @param page Number of page (starting from 0)
     * @param size Page size
     * @return List of books untuk page tertentu
     * @throws SQLException jika operasi database gagal
     */
    public List<Book> findAllWithPagination(int page, int size) throws SQLException {
        String sql = "SELECT * FROM books ORDER BY book_id LIMIT ? OFFSET ?";
        List<Book> books = new ArrayList<>();

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, size);
            pstmt.setInt(2, page * size);

            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                books.add(mapResultSetToBook(rs));
            }
        }

        return books;
    }

    /**
     * Helper method untuk mapping ResultSet ke Book object
     * @param rs ResultSet dari database query
     * @return Book object yang sudah di-mapping
     * @throws SQLException jika mapping gagal
     */
    private Book mapResultSetToBook(ResultSet rs) throws SQLException {
        return Book.builder()
                .bookId(rs.getInt("book_id"))
                .isbn(rs.getString("isbn"))
                .title(rs.getString("title"))
                .authorId(rs.getInt("author_id"))
                .publisherId((Integer) rs.getObject("publisher_id"))
                .categoryId((Integer) rs.getObject("category_id"))
                .publicationYear((Integer) rs.getObject("publication_year"))
                .pages((Integer) rs.getObject("pages"))
                .language(rs.getString("language"))
                .description(rs.getString("description"))
                .totalCopies(rs.getInt("total_copies"))
                .availableCopies(rs.getInt("available_copies"))
                .price(rs.getBigDecimal("price"))
                .location(rs.getString("location"))
                .status(rs.getString("status"))
                .createdAt(rs.getTimestamp("created_at"))
                .updatedAt(rs.getTimestamp("updated_at"))
                .build();
    }
}