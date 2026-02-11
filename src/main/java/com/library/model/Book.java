package com.library.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "books", indexes = {
    @Index(name = "idx_books_isbn", columnList = "isbn", unique = true),
    @Index(name = "idx_books_author", columnList = "author"),
    @Index(name = "idx_books_title", columnList = "title"),
    @Index(name = "idx_books_status", columnList = "availability_status"),
    @Index(name = "idx_books_year", columnList = "published_year")
})
@SQLDelete(sql = "UPDATE books SET deleted = true, deleted_at = CURRENT_TIMESTAMP WHERE id = ?1")
@SQLRestriction("deleted = false")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Title is required")
    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @NotBlank(message = "Author is required")
    @Column(name = "author", nullable = false, length = 100)
    private String author;

    @NotBlank(message = "ISBN is required")
    @Column(name = "isbn", nullable = false, unique = true, length = 20)
    private String isbn;

    @NotNull(message = "Published year is required")
    @Column(name = "published_year", nullable = false)
    private Integer publishedYear;

    @NotNull(message = "Availability status is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "availability_status", nullable = false, length = 20)
    @Builder.Default
    private AvailabilityStatus availabilityStatus = AvailabilityStatus.AVAILABLE;

    @Column(name = "description", length = 1000)
    private String description;

    @Column(name = "genre", length = 50)
    private String genre;

    // Soft delete fields
    @Column(name = "deleted", nullable = false)
    @Builder.Default
    private boolean deleted = false;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    // Audit fields
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;


    public enum AvailabilityStatus {
        AVAILABLE,
        BORROWED,
        RESERVED,
        UNDER_MAINTENANCE
    }

    // Business method to check if book can be wishlisted
    public boolean canBeWishlisted() {
        return availabilityStatus == AvailabilityStatus.BORROWED ||
               availabilityStatus == AvailabilityStatus.RESERVED;
    }

    // Business method to check if book is available for borrowing
    public boolean isAvailableForBorrowing() {
        return availabilityStatus == AvailabilityStatus.AVAILABLE;
    }
}
