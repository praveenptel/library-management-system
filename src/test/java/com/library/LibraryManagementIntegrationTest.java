package com.library;

import com.library.dto.BookDTOs;
import com.library.exception.LibraryException;
import com.library.model.Book;
import com.library.service.BookService;
import com.library.service.WishlistService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.annotation.DirtiesContext;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class LibraryManagementIntegrationTest {

    @Autowired
    private BookService bookService;

    @Autowired
    private WishlistService wishlistService;

    @Test
    void testCreateAndRetrieveBook() {
        BookDTOs.BookRequest request = BookDTOs.BookRequest.builder()
                .title("Test Book Integration")
                .author("Test Author")
                .isbn("978-0-13-468599-1")
                .publishedYear(2020)
                .description("Test Description")
                .genre("Test Genre")
                .build();

        BookDTOs.BookResponse createdBook = bookService.createBook(request);

        assertNotNull(createdBook);
        assertNotNull(createdBook.getId());
        assertEquals("Test Book Integration", createdBook.getTitle());
        assertEquals(Book.AvailabilityStatus.AVAILABLE, createdBook.getAvailabilityStatus());

        BookDTOs.BookResponse retrievedBook = bookService.getBookById(createdBook.getId());
        assertEquals(createdBook.getId(), retrievedBook.getId());
        assertEquals("Test Book Integration", retrievedBook.getTitle());
    }

    @Test
    void testDuplicateIsbnValidation() {
        BookDTOs.BookRequest request = BookDTOs.BookRequest.builder()
                .title("Duplicate Book")
                .author("Test Author")
                .isbn("978-0743273565")
                .publishedYear(2020)
                .build();

        LibraryException exception = assertThrows(LibraryException.class, () -> {
            bookService.createBook(request);
        });

        assertTrue(exception.getMessage().contains("already exists"));
    }

    @Test
    void testSearchBooks() {
        Pageable pageable = PageRequest.of(0, 10);
        BookDTOs.PaginatedBookResponse response = bookService.searchBooks("Rowling", pageable);

        assertNotNull(response);
        assertFalse(response.getContent().isEmpty());
        assertEquals("J.K. Rowling", response.getContent().get(0).getAuthor());
    }

    @Test
    void testGetAllBooksWithPagination() {
        Pageable pageable = PageRequest.of(0, 5);
        BookDTOs.PaginatedBookResponse response = bookService.getAllBooks(pageable);

        assertNotNull(response);
        assertEquals(0, response.getPageNumber());
        assertEquals(5, response.getPageSize());
        assertFalse(response.getContent().isEmpty());
    }

    @Test
    void testUpdateBook() {
        BookDTOs.BookRequest createRequest = BookDTOs.BookRequest.builder()
                .title("Original Title")
                .author("Original Author")
                .isbn("978-0-13-468599-2")
                .publishedYear(2020)
                .build();

        BookDTOs.BookResponse createdBook = bookService.createBook(createRequest);

        BookDTOs.BookUpdateRequest updateRequest = BookDTOs.BookUpdateRequest.builder()
                .title("Updated Title")
                .author("Updated Author")
                .build();

        BookDTOs.BookResponse updatedBook = bookService.updateBook(createdBook.getId(), updateRequest);

        assertEquals("Updated Title", updatedBook.getTitle());
        assertEquals("Updated Author", updatedBook.getAuthor());
    }

    @Test
    void testSoftDelete() {
        BookDTOs.BookRequest request = BookDTOs.BookRequest.builder()
                .title("Book to Delete")
                .author("Test Author")
                .isbn("978-0-13-468599-3")
                .publishedYear(2020)
                .build();

        BookDTOs.BookResponse createdBook = bookService.createBook(request);
        Long bookId = createdBook.getId();

        bookService.deleteBook(bookId);

        assertThrows(LibraryException.class, () -> {
            bookService.getBookById(bookId);
        });
    }

    @Test
    void testBookNotFound() {
        LibraryException exception = assertThrows(LibraryException.class, () -> {
            bookService.getBookById(99999L);
        });

        assertTrue(exception.getMessage().contains("not found"));
    }

    @Test
    void testAsyncNotificationTriggeredOnStatusChange() {
        // Create a new book
        BookDTOs.BookRequest createRequest = BookDTOs.BookRequest.builder()
                .title("Book for Async Test")
                .author("Test Author")
                .isbn("978-0-13-468599-4")
                .publishedYear(2020)
                .build();

        BookDTOs.BookResponse createdBook = bookService.createBook(createRequest);

        // Update status to BORROWED
        BookDTOs.BookUpdateRequest borrowRequest = BookDTOs.BookUpdateRequest.builder()
                .availabilityStatus(Book.AvailabilityStatus.BORROWED)
                .build();

        bookService.updateBook(createdBook.getId(), borrowRequest);

        // Now update from BORROWED to AVAILABLE should trigger async notifications
        BookDTOs.BookUpdateRequest availableRequest = BookDTOs.BookUpdateRequest.builder()
                .availabilityStatus(Book.AvailabilityStatus.AVAILABLE)
                .build();

        long startTime = System.currentTimeMillis();
        BookDTOs.BookResponse updatedBook = bookService.updateBook(createdBook.getId(), availableRequest);
        long endTime = System.currentTimeMillis();

        assertEquals(Book.AvailabilityStatus.AVAILABLE, updatedBook.getAvailabilityStatus());

        // Verify async notification returns quickly (< 500ms)
        assertTrue((endTime - startTime) < 500,
                "API should return quickly with async notifications");
    }

    @Test
    void testWishlistOperations() {
        long count = wishlistService.getWishlistCount(2L);
        assertTrue(count >= 0);
    }
}
