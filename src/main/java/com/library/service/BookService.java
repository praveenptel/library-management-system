package com.library.service;

import com.library.async.WishlistNotificationService;
import com.library.dto.BookDTOs;
import com.library.exception.LibraryException;
import com.library.model.Book;
import com.library.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BookService {

    private final BookRepository bookRepository;
    private final WishlistNotificationService notificationService;

    @Transactional
    public BookDTOs.BookResponse createBook(BookDTOs.BookRequest request) {
        log.info("Creating new book: {}", request.getTitle());

        if (bookRepository.existsByIsbn(request.getIsbn())) {
            throw LibraryException.duplicateIsbn(request.getIsbn());
        }

        Book book = Book.builder()
                .title(request.getTitle())
                .author(request.getAuthor())
                .isbn(request.getIsbn())
                .publishedYear(request.getPublishedYear())
                .description(request.getDescription())
                .genre(request.getGenre())
                .availabilityStatus(Book.AvailabilityStatus.AVAILABLE)
                .build();

        Book savedBook = bookRepository.save(book);
        log.info("Book created successfully with ID: {}", savedBook.getId());
        return mapToResponse(savedBook);
    }

    public BookDTOs.BookResponse getBookById(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> LibraryException.notFound("Book", id));
        return mapToResponse(book);
    }

    public BookDTOs.PaginatedBookResponse getAllBooks(Pageable pageable) {
        Page<Book> bookPage = bookRepository.findAll(pageable);
        return mapToPaginatedResponse(bookPage);
    }

    @Transactional
    public BookDTOs.BookResponse updateBook(Long id, BookDTOs.BookUpdateRequest request) {
        log.info("Updating book with ID: {}", id);

        Book book = bookRepository.findById(id)
                .orElseThrow(() -> LibraryException.notFound("Book", id));

        Book.AvailabilityStatus oldStatus = book.getAvailabilityStatus();

        if (request.getTitle() != null) {
            book.setTitle(request.getTitle());
        }
        if (request.getAuthor() != null) {
            book.setAuthor(request.getAuthor());
        }
        if (request.getPublishedYear() != null) {
            book.setPublishedYear(request.getPublishedYear());
        }
        if (request.getDescription() != null) {
            book.setDescription(request.getDescription());
        }
        if (request.getGenre() != null) {
            book.setGenre(request.getGenre());
        }
        if (request.getAvailabilityStatus() != null) {
            book.setAvailabilityStatus(request.getAvailabilityStatus());
        }

        Book updatedBook = bookRepository.save(book);
        log.info("Book updated successfully: {}", updatedBook.getId());

        // Trigger async notification if book status changed from BORROWED to AVAILABLE
        if (oldStatus == Book.AvailabilityStatus.BORROWED &&
            updatedBook.getAvailabilityStatus() == Book.AvailabilityStatus.AVAILABLE) {
            log.info("Book returned and now available. Triggering async notifications.");
            notificationService.processBookAvailableNotifications(updatedBook);
        }

        return mapToResponse(updatedBook);
    }

    @Transactional
    public void deleteBook(Long id) {
        log.info("Deleting book with ID: {}", id);

        Book book = bookRepository.findById(id)
                .orElseThrow(() -> LibraryException.notFound("Book", id));

        bookRepository.delete(book);
        log.info("Book soft deleted successfully: {}", id);
    }

    public BookDTOs.PaginatedBookResponse searchBooks(String query, Pageable pageable) {
        log.info("Searching books with query: {}", query);
        Page<Book> bookPage = bookRepository.findByTitleOrAuthorContainingIgnoreCase(query, pageable);
        return mapToPaginatedResponse(bookPage);
    }

    public BookDTOs.PaginatedBookResponse getBooksByFilters(String author, Integer publishedYear, Pageable pageable) {
        log.info("Filtering books by author: {}, publishedYear: {}", author, publishedYear);
        
        Page<Book> bookPage;
        
        if (author != null && publishedYear != null) {
            // Filter by both author and year
            bookPage = bookRepository.findByAuthorIgnoreCaseAndPublishedYear(author, publishedYear, pageable);
        } else if (author != null) {
            // Filter by author only
            bookPage = bookRepository.findByAuthorContainingIgnoreCase(author, pageable);
        } else if (publishedYear != null) {
            // Filter by year only
            bookPage = bookRepository.findByPublishedYear(publishedYear, pageable);
        } else {
            // No filters, return all
            bookPage = bookRepository.findAll(pageable);
        }
        
        return mapToPaginatedResponse(bookPage);
    }

    private BookDTOs.BookResponse mapToResponse(Book book) {
        return BookDTOs.BookResponse.builder()
                .id(book.getId())
                .title(book.getTitle())
                .author(book.getAuthor())
                .isbn(book.getIsbn())
                .publishedYear(book.getPublishedYear())
                .availabilityStatus(book.getAvailabilityStatus())
                .description(book.getDescription())
                .genre(book.getGenre())
                .createdAt(book.getCreatedAt())
                .updatedAt(book.getUpdatedAt())
                .build();
    }

    private BookDTOs.PaginatedBookResponse mapToPaginatedResponse(Page<Book> bookPage) {
        List<BookDTOs.BookResponse> content = bookPage.getContent().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        return BookDTOs.PaginatedBookResponse.builder()
                .content(content)
                .pageNumber(bookPage.getNumber())
                .pageSize(bookPage.getSize())
                .totalElements(bookPage.getTotalElements())
                .totalPages(bookPage.getTotalPages())
                .last(bookPage.isLast())
                .first(bookPage.isFirst())
                .build();
    }
}
