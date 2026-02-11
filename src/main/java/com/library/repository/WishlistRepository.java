package com.library.repository;

import com.library.model.Wishlist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WishlistRepository extends JpaRepository<Wishlist, Long> {

    // Find all wishlists for a specific book that haven't been notified yet
    @Query("SELECT w FROM Wishlist w WHERE w.book.id = :bookId AND w.notified = false")
    List<Wishlist> findByBookIdAndNotifiedFalse(@Param("bookId") Long bookId);

    // Find all wishlists for a book (including notified)
    List<Wishlist> findByBookId(Long bookId);

    // Find all wishlists for a user
    List<Wishlist> findByUserId(Long userId);

    // Check if user has already wishlisted a book
    boolean existsByBookIdAndUserId(Long bookId, Long userId);

    // Find specific wishlist entry
    Optional<Wishlist> findByBookIdAndUserId(Long bookId, Long userId);

    // Count wishlists for a book
    long countByBookId(Long bookId);

    // Count active (non-notified) wishlists for a book
    @Query("SELECT COUNT(w) FROM Wishlist w WHERE w.book.id = :bookId AND w.notified = false")
    long countActiveByBookId(@Param("bookId") Long bookId);

}
