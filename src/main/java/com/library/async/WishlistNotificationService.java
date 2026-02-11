package com.library.async;

import com.library.model.Book;
import com.library.model.Wishlist;
import com.library.repository.WishlistRepository;
import lombok.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class WishlistNotificationService {

    private final WishlistRepository wishlistRepository;

    /**
     * Asynchronously processes wishlist notifications when a book becomes available.
     * This method runs in the background and does not block the API response.
     */
    @Async("notificationExecutor")
    @Transactional
    public void processBookAvailableNotifications(Book book) {
        log.info("Starting async notification processing for book: {} (ID: {})", 
                book.getTitle(), book.getId());

        try {
            // Find all users who wishlisted this book and haven't been notified yet
            List<Wishlist> wishlists = wishlistRepository.findByBookIdAndNotifiedFalse(book.getId());

            if (wishlists.isEmpty()) {
                log.info("No active wishlist entries found for book: {}", book.getTitle());
                return;
            }

            log.info("Found {} users to notify for book: {}", wishlists.size(), book.getTitle());

            // Process each wishlist entry
            for (Wishlist wishlist : wishlists) {
                try {
                    // Create and send notification
                    NotificationMessage message = createNotificationMessage(wishlist, book);
                    sendNotification(message);

                    // Mark as notified
                    wishlist.markAsNotified();
                    wishlistRepository.save(wishlist);

                    log.info("Notification prepared for user_id: {} - Book [{}] is now available.",
                            wishlist.getUserId(), book.getTitle());

                } catch (Exception e) {
                    log.error("Failed to send notification to user {} for book {}: {}",
                            wishlist.getUserId(), book.getTitle(), e.getMessage());
                    // Continue with next notification - don't fail entire batch
                }
            }

            log.info("Completed notification processing for book: {}. Notified {} users.",
                    book.getTitle(), wishlists.size());

        } catch (Exception e) {
            log.error("Error processing wishlist notifications for book {}: {}",
                    book.getTitle(), e.getMessage(), e);
        }
    }

    /**
     * Creates a notification message for a user.
     */
    private NotificationMessage createNotificationMessage(Wishlist wishlist, Book book) {
        String messageText = String.format(
                "Good news! The book '%s' by %s that you wishlisted is now available for borrowing.",
                book.getTitle(),
                book.getAuthor()
        );

        return NotificationMessage.builder()
                .userId(wishlist.getUserId())
                .userEmail(wishlist.getUserEmail())
                .bookId(book.getId())
                .bookTitle(book.getTitle())
                .message(messageText)
                .timestamp(LocalDateTime.now())
                .build();
    }

    /**
     * Simulates sending a notification.
     * In a real application, this would send an email, push notification, or SMS.
     */
    private void sendNotification(NotificationMessage message) {
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        log.info("Sending notification to user {}: {}", message.getUserId(), message.getMessage());

        // - Email service (SendGrid, AWS SES)
        // - Push notification service (Firebase, OneSignal)
        // - SMS service (Twilio)
        // - In-app notification system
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
