package com.library.repository;

import com.library.model.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {

    @Query("SELECT b FROM Book b WHERE b.isbn = :isbn")
    Optional<Book> findByIsbnIncludingDeleted(@Param("isbn") String isbn);

    boolean existsByIsbn(String isbn);

    @Query("SELECT b FROM Book b WHERE LOWER(b.title) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(b.author) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<Book> findByTitleOrAuthorContainingIgnoreCase(@Param("search") String search, Pageable pageable);

    // Filter methods for author and publishedYear
    Page<Book> findByAuthorContainingIgnoreCase(String author, Pageable pageable);

    Page<Book> findByPublishedYear(Integer publishedYear, Pageable pageable);

    @Query("SELECT b FROM Book b WHERE LOWER(b.author) = LOWER(:author) AND b.publishedYear = :publishedYear")
    Page<Book> findByAuthorIgnoreCaseAndPublishedYear(@Param("author") String author,
                                                      @Param("publishedYear") Integer publishedYear,
                                                      Pageable pageable);

    List<Book> findByAvailabilityStatus(Book.AvailabilityStatus status);
}
