package com.library.controller;

import com.library.dto.ApiResponse;
import com.library.dto.BookDTOs;
import com.library.service.BookService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/books")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;

    @PostMapping
    public ResponseEntity<ApiResponse<BookDTOs.BookResponse>> createBook(
            @Valid @RequestBody BookDTOs.BookRequest request) {
        BookDTOs.BookResponse response = bookService.createBook(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.created(response));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<BookDTOs.BookResponse>> getBookById(@PathVariable Long id) {
        BookDTOs.BookResponse response = bookService.getBookById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<BookDTOs.PaginatedBookResponse>> getAllBooks(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
        Pageable pageable = PageRequest.of(page, size);
        BookDTOs.PaginatedBookResponse response = bookService.getAllBooks(pageable);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<BookDTOs.BookResponse>> updateBook(
            @PathVariable Long id,
            @Valid @RequestBody BookDTOs.BookUpdateRequest request) {
        BookDTOs.BookResponse response = bookService.updateBook(id, request);
        return ResponseEntity.ok(ApiResponse.success("Book updated successfully", response));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteBook(@PathVariable Long id) {
        bookService.deleteBook(id);
        return ResponseEntity.ok(ApiResponse.success("Book deleted successfully", null));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<BookDTOs.PaginatedBookResponse>> searchBooks(
            @RequestParam String query,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
        Pageable pageable = PageRequest.of(page, size);
        BookDTOs.PaginatedBookResponse response = bookService.searchBooks(query, pageable);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/filter")
    public ResponseEntity<ApiResponse<BookDTOs.PaginatedBookResponse>> getBooksByFilters(
            @RequestParam(required = false) String author,
            @RequestParam(required = false) Integer publishedYear,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
        Pageable pageable = PageRequest.of(page, size);
        BookDTOs.PaginatedBookResponse response = bookService.getBooksByFilters(author, publishedYear, pageable);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
