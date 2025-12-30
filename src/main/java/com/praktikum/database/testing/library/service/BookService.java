package com.praktikum.database.testing.library.service;

import com.praktikum.database.testing.library.dao.BookDAO;
import com.praktikum.database.testing.library.model.Book;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Service layer untuk entity Book
 * Berisi business logic dan validasi sebelum ke DAO
 */
public class BookService {

    private final BookDAO bookDAO;

    public BookService() {
        this.bookDAO = new BookDAO();
    }

    /**
     * Tambah buku baru
     */
    public Book addBook(Book book) throws SQLException {
        // Validasi sederhana
        if (book.getTotalCopies() < 0) {
            throw new IllegalArgumentException("Total copies tidak boleh negatif");
        }

        if (book.getAvailableCopies() == null) {
            book.setAvailableCopies(book.getTotalCopies());
        }

        return bookDAO.create(book);
    }

    /**
     * Cari buku berdasarkan ID
     */
    public Optional<Book> getBookById(Integer bookId) throws SQLException {
        return bookDAO.findById(bookId);
    }

    /**
     * Cari buku berdasarkan ISBN
     */
    public Optional<Book> getBookByIsbn(String isbn) throws SQLException {
        return bookDAO.findByIsbn(isbn);
    }

    /**
     * Ambil semua buku
     */
    public List<Book> getAllBooks() throws SQLException {
        return bookDAO.findAll();
    }

    /**
     * Cari buku berdasarkan judul
     */
    public List<Book> searchBooksByTitle(String title) throws SQLException {
        return bookDAO.searchByTitle(title);
    }

    /**
     * Ambil buku yang masih tersedia
     */
    public List<Book> getAvailableBooks() throws SQLException {
        return bookDAO.findAvailableBooks();
    }

    /**
     * Kurangi available copies (dipanggil saat peminjaman)
     */
    public boolean borrowBook(Integer bookId) throws SQLException {
        return bookDAO.decreaseAvailableCopies(bookId);
    }

    /**
     * Tambah available copies (dipanggil saat pengembalian)
     */
    public boolean returnBook(Integer bookId) throws SQLException {
        return bookDAO.increaseAvailableCopies(bookId);
    }

    /**
     * Hapus buku
     */
    public boolean deleteBook(Integer bookId) throws SQLException {
        return bookDAO.delete(bookId);
    }

    /**
     * Hitung total buku
     */
    public int countAllBooks() throws SQLException {
        return bookDAO.countAll();
    }

    /**
     * Hitung buku yang tersedia
     */
    public int countAvailableBooks() throws SQLException {
        return bookDAO.countAvailableBooks();
    }
}
