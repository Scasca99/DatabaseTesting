package com.praktikum.database.testing.library.dao;

import com.github.javafaker.Faker;
import com.praktikum.database.testing.library.BaseDatabaseTest;
import com.praktikum.database.testing.library.model.Book;
import com.praktikum.database.testing.library.model.Borrowing;
import com.praktikum.database.testing.library.model.User;
import com.praktikum.database.testing.library.utils.IndonesianFakerHelper;

import org.junit.jupiter.api.*;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.ArrayList;

import static org.assertj.core.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("BorrowingDAO CRUD Operations Test Suite")
public class BorrowingDAOTest extends BaseDatabaseTest {

    // DAO
    private static BorrowingDAO borrowingDAO;
    private static UserDAO userDAO;
    private static BookDAO bookDAO;

    // Helper
    private static Faker faker;

    // Test data
    private static User testUser;
    private static Book testBook;
    private static Borrowing testBorrowing;
    private static List<Integer> createdBorrowingIds;

    @BeforeAll
    static void setUpAll() throws SQLException {
        logger.info("Starting BorrowingDAO CRUD Tests");

        borrowingDAO = new BorrowingDAO();
        userDAO = new UserDAO();
        bookDAO = new BookDAO();
        faker = IndonesianFakerHelper.getFaker();
        createdBorrowingIds = new ArrayList<>();

        setupTestData();
    }

    @AfterAll
    static void tearDownAll() throws SQLException {
        logger.info("BorrowingDAO CRUD Tests Completed");

        for (Integer id : createdBorrowingIds) {
            try {
                borrowingDAO.delete(id);
            } catch (SQLException e) {
                logger.warning("Cleanup failed borrowing ID: " + id);
            }
        }

        if (testBook != null && testBook.getBookId() != null) {
            bookDAO.delete(testBook.getBookId());
        }

        if (testUser != null && testUser.getUserId() != null) {
            userDAO.delete(testUser.getUserId());
        }
    }

    private static void setupTestData() throws SQLException {
        testUser = User.builder()
                .username("borrowing_user_" + System.currentTimeMillis())
                .email("borrow@test.com")
                .fullName("Borrowing Test User")
                .role("member")
                .status("active")
                .build();
        testUser = userDAO.create(testUser);

        testBook = Book.builder()
                .isbn("ISBN-" + System.currentTimeMillis())
                .title("Borrowing Test Book")
                .authorId(1)
                .totalCopies(5)
                .availableCopies(5)
                .price(new BigDecimal("50000"))
                .build();
        testBook = bookDAO.create(testBook);
    }

    // ===================== POSITIVE TEST =====================

    @Test
    @Order(1)
    @DisplayName("TC201: Create borrowing with valid data")
    void testCreateBorrowing_ShouldSuccess() throws SQLException {

        Timestamp dueDate = Timestamp.valueOf(LocalDateTime.now().plusDays(14));

        testBorrowing = Borrowing.builder()
                .userId(testUser.getUserId())
                .bookId(testBook.getBookId())
                .dueDate(dueDate)
                .status("borrowed")
                .notes("Test borrowing")
                .build();

        Borrowing result = borrowingDAO.create(testBorrowing);
        createdBorrowingIds.add(result.getBorrowingId());

        assertThat(result).isNotNull();
        assertThat(result.getBorrowingId()).isPositive();
        assertThat(result.getReturnDate()).isNull();
    }

    @Test
    @Order(2)
    @DisplayName("TC202: Find borrowing by ID")
    void testFindBorrowingById() throws SQLException {
        Optional<Borrowing> found =
                borrowingDAO.findById(testBorrowing.getBorrowingId());

        assertThat(found).isPresent();
        assertThat(found.get().getUserId()).isEqualTo(testUser.getUserId());
    }

    @Test
    @Order(3)
    @DisplayName("TC203: Find borrowings by user ID")
    void testFindBorrowingByUserId() throws SQLException {
        List<Borrowing> list =
                borrowingDAO.findByUserId(testUser.getUserId());

        assertThat(list).isNotEmpty();
    }

    @Test
    @Order(4)
    @DisplayName("TC204: Return book")
    void testReturnBook() throws SQLException {

        Borrowing borrowing = createTestBorrowing();
        borrowing = borrowingDAO.create(borrowing);
        createdBorrowingIds.add(borrowing.getBorrowingId());

        boolean returned = borrowingDAO.returnBook(
                borrowing.getBorrowingId(),
                new Timestamp(System.currentTimeMillis())
        );

        assertThat(returned).isTrue();
    }

    // ===================== NEGATIVE TEST =====================

    @Test
    @Order(20)
    @DisplayName("TC220: Create borrowing with invalid user")
    void testCreateBorrowing_InvalidUser() {

        Borrowing invalid = Borrowing.builder()
                .userId(999999)
                .bookId(testBook.getBookId())
                .dueDate(Timestamp.valueOf(LocalDateTime.now().plusDays(7)))
                .build();

        assertThatThrownBy(() -> borrowingDAO.create(invalid))
                .isInstanceOf(SQLException.class);
    }

    // ===================== HELPER =====================

    private Borrowing createTestBorrowing() {
        return Borrowing.builder()
                .userId(testUser.getUserId())
                .bookId(testBook.getBookId())
                .dueDate(Timestamp.valueOf(LocalDateTime.now().plusDays(14)))
                .status("borrowed")
                .notes("Helper borrowing")
                .build();
    }
}
