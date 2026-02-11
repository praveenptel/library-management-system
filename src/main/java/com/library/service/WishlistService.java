package com.library.service;

import com.library.dto.WishlistDTOs;
import com.library.exception.LibraryException;
import com.library.model.Book;
import com.library.model.Wishlist;
import com.library.repository.BookRepository;
import com.library.repository.WishlistRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class WishlistService {

    private final WishlistRepository wishlistRepository;
    private final BookRepository bookRepository;

    /**
     * Add a book to user's wishlist.
     */
    @Transactional
    public WishlistDTOs.WishlistResponse addToWishlist(WishlistDTOs.WishlistRequest request) {
        log.info("Adding book {} to wishlist for user {}", request.getBookId(), request.getUserId());

        // Validate book exists
        Book book = bookRepository.findById(request.getBookId())
                .orElseThrow(() -> LibraryException.notFound("Book", request.getBookId()));

        // Check if book can be wishlisted (only if borrowed or reserved)
        if (!book.canBeWishlisted()) {
            throw LibraryException.bookNotAvailable(book.getId());
        }

        // Check if already wishlisted
        if (wishlistRepository.existsByBookIdAndUserId(request.getBookId(), request.getUserId())) {
            throw new LibraryException(
                    "Book is already in your wishlist",
                    org.springframework.http.HttpStatus.CONFLICT
            );
        }

        // Create wishlist entry
        Wishlist wishlist = Wishlist.builder()
                .book(book)
                .userId(request.getUserId())
                .userEmail(request.getUserEmail())
                .notified(false)
                .build();

        Wishlist savedWishlist = wishlistRepository.save(wishlist);
        log.info("Book added to wishlist. Wishlist ID: {}", savedWishlist.getId());

        return mapToResponse(savedWishlist);
    }

    /**
     * Remove a book from user's wishlist.
     */
    @Transactional
    public void removeFromWishlist(Long bookId, Long userId) {
        log.info("Removing book {} from wishlist for user {}", bookId, userId);

        Wishlist wishlist = wishlistRepository.findByBookIdAndUserId(bookId, userId)
                .orElseThrow(() -> new LibraryException(
                        "Book not found in your wishlist",
                        org.springframework.http.HttpStatus.NOT_FOUND
                ));

        wishlistRepository.delete(wishlist);
        log.info("Book removed from wishlist");
    }

    /**
     * Get all wishlist entries for a user.
     */
    public List<WishlistDTOs.WishlistResponse> getUserWishlist(Long userId) {
        log.info("Fetching wishlist for user: {}", userId);
        
        List<Wishlist> wishlists = wishlistRepository.findByUserId(userId);
        
        return wishlists.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get all users who wishlisted a specific book.
     */
    public List<WishlistDTOs.WishlistResponse> getBookWishlist(Long bookId) {
        log.info("Fetching wishlist entries for book: {}", bookId);
        
        List<Wishlist> wishlists = wishlistRepository.findByBookId(bookId);
        
        return wishlists.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Check if a user has wishlisted a book.
     */
    public boolean isBookWishlisted(Long bookId, Long userId) {
        return wishlistRepository.existsByBookIdAndUserId(bookId, userId);
    }

    /**
     * Get wishlist count for a book.
     */
    public long getWishlistCount(Long bookId) {
        return wishlistRepository.countByBookId(bookId);
    }

    /**
     * Get active (non-notified) wishlist count for a book.
     */
    public long getActiveWishlistCount(Long bookId) {
        return wishlistRepository.countActiveByBookId(bookId);
    }

    // ==================== Helper Methods ====================

    private WishlistDTOs.WishlistResponse mapToResponse(Wishlist wishlist) {
        return WishlistDTOs.WishlistResponse.builder()
                .id(wishlist.getId())
                .bookId(wishlist.getBook().getId())
                .bookTitle(wishlist.getBook().getTitle())
                .userId(wishlist.getUserId())
                .userEmail(wishlist.getUserEmail())
                .notified(wishlist.isNotified())
                .notificationSentAt(wishlist.getNotificationSentAt())
                .createdAt(wishlist.getCreatedAt())
                .build();
    }
}
