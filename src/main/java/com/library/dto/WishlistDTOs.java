package com.library.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDateTime;

public class WishlistDTOs {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class WishlistRequest {
        @NotNull(message = "Book ID is required")
        private Long bookId;

        @NotNull(message = "User ID is required")
        private Long userId;

        @Email(message = "Invalid email format")
        private String userEmail;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class WishlistResponse {
        private Long id;
        private Long bookId;
        private String bookTitle;
        private Long userId;
        private String userEmail;
        private boolean notified;
        private LocalDateTime notificationSentAt;
        private LocalDateTime createdAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class NotificationMessage {
        private Long userId;
        private String userEmail;
        private Long bookId;
        private String bookTitle;
        private String message;
        private LocalDateTime timestamp;
    }
}
