package com.booklibrary.repository;

import com.booklibrary.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {

    List<Book> findByTitleContainingIgnoreCase(String title);

    List<Book> findByStatus(Book.ReadStatus status);

    @Query("SELECT b FROM Book b JOIN b.genres g WHERE g.name = :genreName")
    List<Book> findByGenreName(@Param("genreName") String genreName);

    @Query("SELECT b FROM Book b JOIN b.authors a WHERE a.name = :authorName")
    List<Book> findByAuthorName(@Param("authorName") String authorName);

    boolean existsByOpenLibraryKey(String openLibraryKey);

    @Modifying
    @Query(value = "DELETE FROM book_authors WHERE book_id = :bookId", nativeQuery = true)
    void deleteBookAuthorsByBookId(@Param("bookId") Long bookId);

    @Modifying
    @Query(value = "DELETE FROM book_genres WHERE book_id = :bookId", nativeQuery = true)
    void deleteBookGenresByBookId(@Param("bookId") Long bookId);
}
