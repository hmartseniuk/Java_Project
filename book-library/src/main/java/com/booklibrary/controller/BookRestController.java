package com.booklibrary.controller;

import com.booklibrary.dto.BookDto;
import com.booklibrary.service.BookService;
import com.booklibrary.service.OpenLibraryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
public class BookRestController {

    private final BookService bookService;
    private final OpenLibraryService openLibraryService;

    // ─── CRUD ────────────────────────────────────────────────────────────────

    @GetMapping
    public List<BookDto> getAllBooks() {
        return bookService.getAllBooks();
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookDto> getBookById(@PathVariable Long id) {
        return bookService.getBookById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<BookDto> createBook(@RequestBody BookDto dto) {
        BookDto created = bookService.createBook(dto);
        return ResponseEntity.ok(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<BookDto> updateBook(@PathVariable Long id, @RequestBody BookDto dto) {
        return bookService.updateBook(id, dto)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBook(@PathVariable Long id) {
        boolean deleted = bookService.deleteBook(id);
        return deleted ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    // ─── Status ──────────────────────────────────────────────────────────────

    @PatchMapping("/{id}/status")
    public ResponseEntity<Void> updateStatus(@PathVariable Long id,
                                             @RequestParam String status) {
        boolean updated = bookService.updateStatus(id, status);
        return updated ? ResponseEntity.ok().build() : ResponseEntity.notFound().build();
    }

    // ─── Search ──────────────────────────────────────────────────────────────

    @GetMapping("/search")
    public List<BookDto> search(@RequestParam String q) {
        return bookService.searchBooks(q);
    }

    @GetMapping("/by-genre")
    public List<BookDto> byGenre(@RequestParam String genre) {
        return bookService.getBooksByGenre(genre);
    }

    @GetMapping("/by-author")
    public List<BookDto> byAuthor(@RequestParam String author) {
        return bookService.getBooksByAuthor(author);
    }

    // ─── Import from Open Library ────────────────────────────────────────────

    @PostMapping("/import/popular")
    public ResponseEntity<Map<String, Object>> importPopular() {
        int count = openLibraryService.importPopularBooks();
        return ResponseEntity.ok(Map.of("imported", count, "source", "Open Library (fiction/rating)"));
    }

    @PostMapping("/import/classics")
    public ResponseEntity<Map<String, Object>> importClassics() {
        int count = openLibraryService.importClassics();
        return ResponseEntity.ok(Map.of("imported", count, "source", "Open Library (classics)"));
    }

    @PostMapping("/import/search")
    public ResponseEntity<Map<String, Object>> importByQuery(@RequestParam String q) {
        int count = openLibraryService.importBooksByQuery(q);
        return ResponseEntity.ok(Map.of("imported", count, "query", q));
    }

    // ─── Stats ───────────────────────────────────────────────────────────────

    @GetMapping("/stats")
    public Map<String, Long> stats() {
        return Map.of(
                "total",      bookService.getTotalCount(),
                "read",       bookService.getCountByStatus("READ"),
                "reading",    bookService.getCountByStatus("READING"),
                "wantToRead", bookService.getCountByStatus("WANT_TO_READ"),
                "dropped",    bookService.getCountByStatus("DROPPED")
        );
    }
}
