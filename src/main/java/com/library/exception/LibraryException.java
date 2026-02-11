package com.library.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class LibraryException extends RuntimeException {

    private final HttpStatus status;
    private final String errorCode;

    public LibraryException(String message, HttpStatus status) {
        super(message);
        this.status = status;
        this.errorCode = status.name();
    }

    public LibraryException(String message, HttpStatus status, String errorCode) {
        super(message);
        this.status = status;
        this.errorCode = errorCode;
    }

    public LibraryException(String message, Throwable cause, HttpStatus status) {
        super(message, cause);
        this.status = status;
        this.errorCode = status.name();
    }

    // Common exceptions
    public static LibraryException notFound(String resource, Long id) {
        return new LibraryException(
            String.format("%s not found with id: %d", resource, id),
            HttpStatus.NOT_FOUND
        );
    }

    public static LibraryException duplicateIsbn(String isbn) {
        return new LibraryException(
            String.format("Book with ISBN '%s' already exists", isbn),
            HttpStatus.CONFLICT,
            "DUPLICATE_ISBN"
        );
    }

    public static LibraryException invalidStatusTransition(String from, String to) {
        return new LibraryException(
            String.format("Invalid status transition from '%s' to '%s'", from, to),
            HttpStatus.BAD_REQUEST,
            "INVALID_STATUS_TRANSITION"
        );
    }

    public static LibraryException bookNotAvailable(Long bookId) {
        return new LibraryException(
            String.format("Book with id %d is not available for wishlisting", bookId),
            HttpStatus.BAD_REQUEST,
            "BOOK_NOT_AVAILABLE"
        );
    }
}
