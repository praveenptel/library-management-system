package com.library.dto;

import com.library.model.Book;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDateTime;

public class BookDTOs {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BookRequest {
        @NotBlank(message = "Title is required")
        private String title;

        @NotBlank(message = "Author is required")
        private String author;

        @NotBlank(message = "ISBN is required")
        private String isbn;

        @NotNull(message = "Published year is required")
        private Integer publishedYear;

        private String description;
        private String genre;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BookUpdateRequest {
        private String title;
        private String author;
        private Integer publishedYear;
        private Book.AvailabilityStatus availabilityStatus;
        private String description;
        private String genre;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BookResponse {
        private Long id;
        private String title;
        private String author;
        private String isbn;
        private Integer publishedYear;
        private Book.AvailabilityStatus availabilityStatus;
        private String description;
        private String genre;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }


    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PaginatedBookResponse {
        private java.util.List<BookResponse> content;
        private int pageNumber;
        private int pageSize;
        private long totalElements;
        private int totalPages;
        private boolean last;
        private boolean first;
    }
}
