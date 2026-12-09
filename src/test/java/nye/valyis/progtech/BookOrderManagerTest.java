package nye.valyis.progtech;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BookOrderManagerTest {
    private BookOrderManager manager;
    private Book sampleBook;

    @BeforeEach
    void setUp() {
        manager = new BookOrderManager();
        sampleBook = new Book("Java Programming", 100.0, 10);
        manager.addBookToInventory(sampleBook);
    }

    @AfterEach
    void tearDown() {
        manager = null;
        sampleBook = null;
    }

    @Test
    void testCalculateOrderTotalStandard() {
        double total = manager.calculateOrderTotal("Java Programming", 2);
        assertEquals(200.0, total, 0.001, "Total should be 200.0 without discount.");
    }

    @Test
    void testCalculateOrderTotalWithDiscount() {
        manager.setDiscountRate(0.1);
        double total = manager.calculateOrderTotal("Java Programming", 2);
        assertEquals(180.0, total, 0.001, "Total should be 180.0 with 10% discount.");
    }

    @Test
    void testCalculateOrderTotalNullTitleThrowsException() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            manager.calculateOrderTotal(null, 1);
        });
        assertEquals("Book title cannot be null or empty.", exception.getMessage());
    }

    @Test
    void testAddNullBookThrowsException() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> manager.addBookToInventory(null));
        assertEquals("Book cannot be null.", exception.getMessage());
    }

    @Test
    void testSetInvalidDiscountRateThrowsException() {
        Exception below = assertThrows(IllegalArgumentException.class, () -> manager.setDiscountRate(-0.01));
        Exception above = assertThrows(IllegalArgumentException.class, () -> manager.setDiscountRate(1.01));
        assertEquals("Discount rate must be between 0.0 and 1.0.", below.getMessage());
        assertEquals("Discount rate must be between 0.0 and 1.0.", above.getMessage());
    }

    @Test
    void testSetDiscountRateBoundaryValuesAreAccepted() {
        manager.setDiscountRate(0.0);
        assertEquals(200.0, manager.calculateOrderTotal("Java Programming", 2), 0.001);
        manager.setDiscountRate(1.0);
        assertEquals(0.0, manager.calculateOrderTotal("Java Programming", 2), 0.001);
    }

    @Test
    void testCalculateOrderTotalInsufficientStock() {
        Exception exception = assertThrows(IllegalStateException.class,
                () -> manager.calculateOrderTotal("Java Programming", 11));
        assertEquals("Insufficient stock available.", exception.getMessage());
    }

    @Test
    void testCalculateOrderTotalExactStockIsAllowed() {
        assertEquals(1000.0, manager.calculateOrderTotal("Java Programming", 10), 0.001);
    }

    @Test
    void testCalculateOrderTotalEmptyOrBlankTitleThrowsException() {
        Exception empty = assertThrows(IllegalArgumentException.class, () -> manager.calculateOrderTotal("", 1));
        Exception blank = assertThrows(IllegalArgumentException.class, () -> manager.calculateOrderTotal("   ", 1));
        assertEquals("Book title cannot be null or empty.", empty.getMessage());
        assertEquals("Book title cannot be null or empty.", blank.getMessage());
    }

    @Test
    void testCalculateOrderTotalNonPositiveQuantityThrowsException() {
        Exception zero = assertThrows(IllegalArgumentException.class,
                () -> manager.calculateOrderTotal("Java Programming", 0));
        Exception negative = assertThrows(IllegalArgumentException.class,
                () -> manager.calculateOrderTotal("Java Programming", -3));
        assertEquals("Quantity must be greater than zero.", zero.getMessage());
        assertEquals("Quantity must be greater than zero.", negative.getMessage());
    }

    @Test
    void testCalculateOrderTotalUnknownBookThrowsException() {
        Exception exception = assertThrows(IllegalStateException.class,
                () -> manager.calculateOrderTotal("Unknown Book", 1));
        assertEquals("Book not found in inventory.", exception.getMessage());
    }

    @Test
    void testCalculateOrderTotalFindsBookThatIsNotFirst() {
        manager.addBookToInventory(new Book("Clean Code", 50.0, 5));
        assertEquals(100.0, manager.calculateOrderTotal("Clean Code", 2), 0.001);
    }

    @Test
    void testProcessCheckoutSuccessAndStockReduction() {
        boolean result = manager.processCheckout("Java Programming", 3, false);
        assertTrue(result);
        assertEquals(7, sampleBook.getStock());
    }

    @Test
    void testProcessCheckoutWithExpressShippingAlsoReducesStock() {
        assertTrue(manager.processCheckout("Java Programming", 10, true));
        assertEquals(0, sampleBook.getStock());
    }

    @Test
    void testProcessCheckoutReducesOnlyTheOrderedBook() {
        Book other = new Book("Clean Code", 50.0, 5);
        manager.addBookToInventory(other);
        assertTrue(manager.processCheckout("Clean Code", 2, false));
        assertEquals(3, other.getStock());
        assertEquals(10, sampleBook.getStock());
    }

    @Test
    void testProcessCheckoutInvalidInputReturnsFalseAndKeepsStock() {
        assertFalse(manager.processCheckout(null, 1, false));
        assertFalse(manager.processCheckout("Java Programming", 0, false));
        assertFalse(manager.processCheckout("Java Programming", -1, false));
        assertEquals(10, sampleBook.getStock());
    }

    @Test
    void testProcessCheckoutUnknownBookOrTooLargeQuantityKeepsStock() {
        assertThrows(IllegalStateException.class, () -> manager.processCheckout("Unknown Book", 1, false));
        assertThrows(IllegalStateException.class, () -> manager.processCheckout("Java Programming", 11, false));
        assertEquals(10, sampleBook.getStock());
    }

    @Test
    void testBookGettersAndStockSetter() {
        Book book = new Book("Clean Code", 49.5, 4);
        book.setStock(9);
        assertEquals("Clean Code", book.getTitle());
        assertEquals(49.5, book.getPrice(), 0.001);
        assertEquals(9, book.getStock());
    }
}
