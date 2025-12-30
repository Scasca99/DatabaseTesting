package com.praktikum.database.testing.library.integration;

import com.github.javafaker.Faker;
import com.praktikum.database.testing.library.BaseDatabaseTest;
import com.praktikum.database.testing.library.dao.BookDAO;
import com.praktikum.database.testing.library.dao.BorrowingDAO;
import com.praktikum.database.testing.library.dao.UserDAO;
import com.praktikum.database.testing.library.model.Book;
import com.praktikum.database.testing.library.model.Borrowing;
import com.praktikum.database.testing.library.model.User;
import com.praktikum.database.testing.library.service.BorrowingService;
import com.praktikum.database.testing.library.utils.IndonesianFakerHelper;
import org.junit.jupiter.api.*;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.*;

/**
 * User Booking Integration Test Suite
 * Fokus pada integrasi User ↔ Borrowing
 * Menguji borrowing history, active borrowing, dan edge cases
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("User Booking Integration Test Suite")
public class UserBookIntegrationTest extends BaseDatabaseTest {

    private static UserDAO userDAO;
    private static BookDAO bookDAO;
    private static BorrowingDAO borrowingDAO;
    private static BorrowingService borrowingService;
    private static Faker faker;

    private static Set<Integer> testUserIds;
    private static Set<Integer> testBookIds;
    private static Set<Integer> testBorrowingIds;

    @BeforeAll
    static void setUpAll() {
        logger.info("Starting User Booking Integration Tests");

        userDAO = new UserDAO();
        bookDAO = new BookDAO();
        borrowingDAO = new BorrowingDAO();
        borrowingService = new BorrowingService(userDAO, bookDAO, borrowingDAO);
        faker = IndonesianFakerHelper.getFaker();

        testUserIds = new HashSet<>();
        testBookIds = new HashSet<>();
        testBorrowingIds = new HashSet<>();
    }

    @AfterAll
    static void tearDownAll() {
        logger.info("User Booking Integration Tests Completed");
        cleanupTestData();
    }

    private static void cleanupTestData() {
        logger.info("Cleaning up test data...");

        testBorrowingIds.forEach(id -> {
            try {
                borrowingDAO.delete(id);
            } catch (SQLException ignored) {}
        });

        testBookIds.forEach(id -> {
            try {
                bookDAO.delete(id);
            } catch (SQLException ignored) {}
        });

        testUserIds.forEach(id -> {
            try {
                userDAO.delete(id);
            } catch (SQLException ignored) {}
        });
    }

    //
    // HELPER METHODS
    //
    private User createTestUser() throws SQLException {
        User user = User.builder()
                .username("user_" + System.nanoTime())
                .email(IndonesianFakerHelper.generateIndonesianEmail())
                .fullName(IndonesianFakerHelper.generateIndonesianName())
                .phone(IndonesianFakerHelper.generateIndonesianPhone())
                .role("member")
                .status("active")
                .build();

        user = userDAO.create(user);
        testUserIds.add(user.getUserId());
        return user;
    }

    private Book createTestBook() throws SQLException {
        Book book = Book.builder()
                .isbn("ISBN-" + System.nanoTime())
                .title("User Booking Test - " + faker.book().title())
                .authorId(1)
                .publisherId(1)
                .categoryId(1)
                .publicationYear(2023)
                .pages(200)
                .language("Indonesia")
                .description("Integration test book")
                .totalCopies(3)
                .availableCopies(3)
                .price(new BigDecimal("85000.00"))
                .location("Rak-UBIT")
                .status("available")
                .build();

        book = bookDAO.create(book);
        testBookIds.add(book.getBookId());
        return book;
    }

    //
    // TEST CASES
    //

    @Test
    @Order(1)
    @DisplayName("TC501: User with no borrowing history")
    void testUserWithNoBorrowingHistory() throws SQLException {
        User user = createTestUser();

        List<Borrowing> borrowings =
                borrowingDAO.findByUserId(user.getUserId());

        assertThat(borrowings).isNotNull();
        assertThat(borrowings).isEmpty();
        logger.info("TC501 PASSED: User with no borrowing history.");
    }

    @Test
    @Order(2)
    @DisplayName("TC502: User with single active borrowing")
    void testUserWithSingleActiveBorrowing() throws SQLException {
        User user = createTestUser();
        Book book = createTestBook();

        Borrowing borrowing = borrowingService.borrowBook(
                user.getUserId(),
                book.getBookId(),
                7
        );
        testBorrowingIds.add(borrowing.getBorrowingId());

        List<Borrowing> borrowings =
                borrowingDAO.findByUserId(user.getUserId());

        assertThat(borrowings).hasSize(1);
        assertThat(borrowings.get(0).getStatus()).isEqualTo("borrowed");
        assertThat(borrowings.get(0).getReturnDate()).isNull();

        logger.info("TC502 PASSED: User with single active borrowing.");
    }

    @Test
    @Order(3)
    @DisplayName("TC503: User with multiple borrowings (active + returned)")
    void testUserWithMultipleBorrowings() throws SQLException {
        User user = createTestUser();
        Book book1 = createTestBook();
        Book book2 = createTestBook();

        Borrowing b1 = borrowingService.borrowBook(
                user.getUserId(), book1.getBookId(), 7);
        Borrowing b2 = borrowingService.borrowBook(
                user.getUserId(), book2.getBookId(), 7);

        testBorrowingIds.add(b1.getBorrowingId());
        testBorrowingIds.add(b2.getBorrowingId());

        borrowingService.returnBook(b1.getBorrowingId());

        List<Borrowing> borrowings =
                borrowingDAO.findByUserId(user.getUserId());

        assertThat(borrowings).hasSize(2);

        assertThat(borrowings)
                .extracting(Borrowing::getStatus)
                .containsExactlyInAnyOrder("borrowed", "returned");

        logger.info("TC503 PASSED: User with mixed borrowing history.");
    }

    @Test
    @Order(4)
    @DisplayName("TC504: Count active borrowings per user")
    void testCountActiveBorrowingsPerUser() throws SQLException {
        User user = createTestUser();
        Book book1 = createTestBook();
        Book book2 = createTestBook();

        Borrowing b1 = borrowingService.borrowBook(
                user.getUserId(), book1.getBookId(), 7);
        Borrowing b2 = borrowingService.borrowBook(
                user.getUserId(), book2.getBookId(), 7);

        testBorrowingIds.add(b1.getBorrowingId());
        testBorrowingIds.add(b2.getBorrowingId());

        borrowingService.returnBook(b1.getBorrowingId());

        int activeCount =
                borrowingDAO.countActiveBorrowingsByUser(user.getUserId());

        assertThat(activeCount).isEqualTo(1);

        logger.info("TC504 PASSED: Active borrowing count correct.");
    }

    @Test
    @Order(5)
    @DisplayName("TC505: Borrowing history ordered by borrow date")
    void testBorrowingHistoryOrder() throws SQLException {
        User user = createTestUser();
        Book book1 = createTestBook();
        Book book2 = createTestBook();

        Borrowing first = borrowingService.borrowBook(
                user.getUserId(), book1.getBookId(), 7);
        Borrowing second = borrowingService.borrowBook(
                user.getUserId(), book2.getBookId(), 7);

        testBorrowingIds.add(first.getBorrowingId());
        testBorrowingIds.add(second.getBorrowingId());

        List<Borrowing> borrowings =
                borrowingDAO.findByUserId(user.getUserId());

        assertThat(borrowings).hasSize(2);
        assertThat(borrowings.get(0).getBorrowDate())
                .isBeforeOrEqualTo(borrowings.get(1).getBorrowDate());

        logger.info("TC505 PASSED: Borrowing history ordering valid.");
    }
}

