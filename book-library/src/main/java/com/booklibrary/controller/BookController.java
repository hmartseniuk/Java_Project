package com.booklibrary.controller;

import com.booklibrary.dto.BookDto;
import com.booklibrary.entity.Book;
import com.booklibrary.service.BookService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;

    @GetMapping("/")
    public String home(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String genre,
            @RequestParam(required = false) String author,
            Model model) {

        List<BookDto> books;

        if (search != null && !search.isBlank()) {
            books = bookService.searchBooks(search);
            model.addAttribute("currentSearch", search);
        } else if (status != null && !status.isBlank()) {
            books = bookService.getBooksByStatus(status);
            model.addAttribute("currentStatus", status);
        } else if (genre != null && !genre.isBlank()) {
            books = bookService.getBooksByGenre(genre);
            model.addAttribute("currentGenre", genre);
        } else if (author != null && !author.isBlank()) {
            books = bookService.getBooksByAuthor(author);
            model.addAttribute("currentAuthor", author);
        } else {
            books = bookService.getAllBooks();
        }

        Map<String, Long> stats = new HashMap<>();
        stats.put("total",      bookService.getTotalCount());
        stats.put("read",       bookService.getCountByStatus("READ"));
        stats.put("reading",    bookService.getCountByStatus("READING"));
        stats.put("wantToRead", bookService.getCountByStatus("WANT_TO_READ"));

        model.addAttribute("books",    books);
        model.addAttribute("genres",   bookService.getAllGenres());
        model.addAttribute("authors",  bookService.getAllAuthors());
        model.addAttribute("stats",    stats);
        model.addAttribute("statuses", Book.ReadStatus.values());

        return "index";
    }

    @GetMapping("/books/{id}")
    public String bookDetail(@PathVariable Long id, Model model) {
        return bookService.getBookById(id)
                .map(book -> {
                    model.addAttribute("book", book);
                    model.addAttribute("statuses", Book.ReadStatus.values());
                    return "book-detail";
                })
                .orElse("redirect:/");
    }

    @PostMapping("/books/{id}/status")
    public String updateStatus(@PathVariable Long id,
                               @RequestParam String status,
                               RedirectAttributes redirectAttributes) {
        bookService.updateStatus(id, status);
        redirectAttributes.addFlashAttribute("success", "Статус оновлено!");
        return "redirect:/books/" + id;
    }

    @PostMapping("/books/{id}/review")
    public String addReview(@PathVariable Long id,
                            @RequestParam String text,
                            @RequestParam Integer rating,
                            RedirectAttributes redirectAttributes) {
        if (rating < 1 || rating > 5) {
            redirectAttributes.addFlashAttribute("error", "Рейтинг повинен бути від 1 до 5!");
            return "redirect:/books/" + id;
        }
        bookService.addReview(id, text, rating);
        redirectAttributes.addFlashAttribute("success", "Відгук додано!");
        return "redirect:/books/" + id;
    }

    @PostMapping("/books/{bookId}/review/{reviewId}/delete")
    public String deleteReview(@PathVariable Long bookId,
                               @PathVariable Long reviewId,
                               RedirectAttributes redirectAttributes) {
        bookService.deleteReview(reviewId);
        redirectAttributes.addFlashAttribute("success", "Відгук видалено!");
        return "redirect:/books/" + bookId;
    }

    @PostMapping("/books/{id}/delete")
    public String deleteBook(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        bookService.deleteBook(id);
        redirectAttributes.addFlashAttribute("success", "Книгу видалено!");
        return "redirect:/";
    }
}
