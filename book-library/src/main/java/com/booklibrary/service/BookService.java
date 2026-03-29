package com.booklibrary.service;

import com.booklibrary.dto.BookDto;
import com.booklibrary.dto.ReviewDto;
import com.booklibrary.entity.*;
import com.booklibrary.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class BookService {

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;
    private final GenreRepository genreRepository;
    private final ReviewRepository reviewRepository;

    public List<BookDto> getAllBooks() {
        return bookRepository.findAll().stream()
                .map(BookDto::fromEntity)
                .collect(Collectors.toList());
    }

    public Optional<BookDto> getBookById(Long id) {
        return bookRepository.findById(id)
                .map(BookDto::fromEntity);
    }

    public List<BookDto> searchBooks(String title) {
        return bookRepository.findByTitleContainingIgnoreCase(title).stream()
                .map(BookDto::fromEntity)
                .collect(Collectors.toList());
    }

    public List<BookDto> getBooksByStatus(String status) {
        try {
            Book.ReadStatus readStatus = Book.ReadStatus.valueOf(status.toUpperCase());
            return bookRepository.findByStatus(readStatus).stream()
                    .map(BookDto::fromEntity)
                    .collect(Collectors.toList());
        } catch (IllegalArgumentException e) {
            return List.of();
        }
    }

    public List<BookDto> getBooksByGenre(String genre) {
        return bookRepository.findByGenreName(genre).stream()
                .map(BookDto::fromEntity)
                .collect(Collectors.toList());
    }

    public List<BookDto> getBooksByAuthor(String author) {
        return bookRepository.findByAuthorName(author).stream()
                .map(BookDto::fromEntity)
                .collect(Collectors.toList());
    }

    public List<String> getAllGenres() {
        return genreRepository.findAll().stream()
                .map(Genre::getName)
                .sorted()
                .collect(Collectors.toList());
    }

    public List<String> getAllAuthors() {
        return authorRepository.findAll().stream()
                .map(Author::getName)
                .sorted()
                .collect(Collectors.toList());
    }

    public BookDto createBook(BookDto dto) {
        Book book = new Book();
        fillBookFromDto(book, dto);
        return BookDto.fromEntity(bookRepository.save(book));
    }

    public Optional<BookDto> updateBook(Long id, BookDto dto) {
        return bookRepository.findById(id).map(book -> {
            fillBookFromDto(book, dto);
            return BookDto.fromEntity(bookRepository.save(book));
        });
    }

    public boolean updateStatus(Long id, String status) {
        return bookRepository.findById(id).map(book -> {
            book.setStatus(Book.ReadStatus.valueOf(status.toUpperCase()));
            bookRepository.save(book);
            return true;
        }).orElse(false);
    }

    public boolean deleteBook(Long id) {
        if (bookRepository.existsById(id)) {
            bookRepository.deleteBookAuthorsByBookId(id);
            bookRepository.deleteBookGenresByBookId(id);
            bookRepository.deleteById(id);
            return true;
        }
        return false;
    }

    public ReviewDto addReview(Long bookId, String text, Integer rating) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Book not found: " + bookId));
        Review review = new Review();
        review.setBook(book);
        review.setText(text);
        review.setRating(rating);
        review.setCreatedAt(LocalDateTime.now());
        return ReviewDto.fromEntity(reviewRepository.save(review));
    }

    public boolean deleteReview(Long reviewId) {
        if (reviewRepository.existsById(reviewId)) {
            reviewRepository.deleteById(reviewId);
            return true;
        }
        return false;
    }

    public long getTotalCount() {
        return bookRepository.count();
    }

    public long getCountByStatus(String status) {
        try {
            return bookRepository.findByStatus(Book.ReadStatus.valueOf(status)).size();
        } catch (IllegalArgumentException e) {
            return 0;
        }
    }

    private void fillBookFromDto(Book book, BookDto dto) {
        book.setTitle(dto.getTitle());
        book.setDescription(dto.getDescription());
        book.setCoverUrl(dto.getCoverUrl());
        book.setPublishYear(dto.getPublishYear());
        book.setIsbn(dto.getIsbn());
        book.setOpenLibraryKey(dto.getOpenLibraryKey());
        if (dto.getStatus() != null) {
            book.setStatus(Book.ReadStatus.valueOf(dto.getStatus()));
        }
        if (dto.getAuthors() != null) {
            Set<Author> authors = dto.getAuthors().stream()
                    .map(name -> authorRepository.findByName(name)
                            .orElseGet(() -> authorRepository.save(new Author(name))))
                    .collect(Collectors.toSet());
            book.setAuthors(authors);
        }
        if (dto.getGenres() != null) {
            Set<Genre> genres = dto.getGenres().stream()
                    .map(name -> genreRepository.findByName(name)
                            .orElseGet(() -> genreRepository.save(new Genre(name))))
                    .collect(Collectors.toSet());
            book.setGenres(genres);
        }
    }
}
