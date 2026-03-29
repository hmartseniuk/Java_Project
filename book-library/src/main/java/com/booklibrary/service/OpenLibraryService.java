package com.booklibrary.service;

import com.booklibrary.dto.OpenLibraryResponse;
import com.booklibrary.entity.Author;
import com.booklibrary.entity.Book;
import com.booklibrary.entity.Genre;
import com.booklibrary.repository.AuthorRepository;
import com.booklibrary.repository.BookRepository;
import com.booklibrary.repository.GenreRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class OpenLibraryService {

    @Value("${openlibrary.api.base-url}")
    private String baseUrl;

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;
    private final GenreRepository genreRepository;
    private final RestTemplate restTemplate;
    private final OpenLibraryHtmlParser htmlParser;

    /**
     * Searches Open Library for books by query and imports results into the DB.
     * Mirrors TmdbService.importPopularMovies() in structure.
     */
    public int importBooksByQuery(String query) {
        String url = UriComponentsBuilder.fromHttpUrl(baseUrl + "/search.json")
                .queryParam("q", query)
                .queryParam("limit", 20)
                .queryParam("fields", "key,title,author_name,cover_i,first_publish_year,subject,isbn")
                .toUriString();

        try {
            OpenLibraryResponse response = restTemplate.getForObject(url, OpenLibraryResponse.class);
            if (response == null || response.getDocs() == null) {
                log.warn("Empty response from Open Library for query: {}", query);
                return 0;
            }

            int count = 0;
            for (OpenLibraryResponse.OpenLibraryBook olBook : response.getDocs()) {
                if (olBook.getKey() == null) continue;
                if (bookRepository.existsByOpenLibraryKey(olBook.getKey())) continue;

                Book book = mapToBook(olBook);
                bookRepository.save(book);
                count++;
            }
            log.info("Imported {} books from Open Library for query '{}'", count, query);
            return count;

        } catch (Exception e) {
            log.error("Error importing books from Open Library: {}", e.getMessage());
            throw new RuntimeException("Failed to import books: " + e.getMessage());
        }
    }

    /**
     * Imports trending/popular books by searching well-known subjects.
     */
    public int importPopularBooks() {
        return importBooksByQuery("subject:fiction&sort=rating");
    }

    /**
     * Imports classic books.
     */
    public int importClassics() {
        return importBooksByQuery("subject:classics");
    }

    private Book mapToBook(OpenLibraryResponse.OpenLibraryBook olBook) {
        Book book = new Book();
        book.setTitle(olBook.getTitle());
        book.setOpenLibraryKey(olBook.getKey());
        book.setCoverUrl(olBook.getCoverUrl());
        book.setPublishYear(olBook.getFirstPublishYear());
        book.setIsbn(olBook.getFirstIsbn());
        book.setStatus(Book.ReadStatus.WANT_TO_READ);

        // Authors
        Set<Author> authors = new HashSet<>();
        if (olBook.getAuthorName() != null) {
            for (String authorName : olBook.getAuthorName()) {
                Author author = authorRepository.findByName(authorName)
                        .orElseGet(() -> authorRepository.save(new Author(authorName)));
                authors.add(author);
            }
        }
        book.setAuthors(authors);

        // Genres — from Open Library "subject" list (take first 3)
        Set<Genre> genres = new HashSet<>();
        if (olBook.getSubject() != null) {
            List<String> subjects = olBook.getSubject().stream()
                    .filter(s -> s.length() < 30) // skip overly specific subjects
                    .limit(3)
                    .toList();
            for (String subjectName : subjects) {
                String normalised = capitalise(subjectName);
                Genre genre = genreRepository.findByName(normalised)
                        .orElseGet(() -> genreRepository.save(new Genre(normalised)));
                genres.add(genre);
            }
        }
        book.setGenres(genres);

        // HTML parse richer description from the works page
        String description = htmlParser.fetchDescription(olBook.getKey());
        book.setDescription(description);

        return book;
    }

    private String capitalise(String s) {
        if (s == null || s.isEmpty()) return s;
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }
}
