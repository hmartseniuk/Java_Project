package com.booklibrary.dto;

import com.booklibrary.entity.Author;
import com.booklibrary.entity.Book;
import com.booklibrary.entity.Genre;
import com.booklibrary.entity.Review;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookDto {

    private Long id;
    private String title;
    private String description;
    private String coverUrl;
    private Integer publishYear;
    private String isbn;
    private String openLibraryKey;
    private String status;
    private Set<String> authors;
    private Set<String> genres;
    private List<ReviewDto> reviews;
    private Double averageRating;

    public static BookDto fromEntity(Book book) {
        BookDto dto = new BookDto();
        dto.setId(book.getId());
        dto.setTitle(book.getTitle());
        dto.setDescription(book.getDescription());
        dto.setCoverUrl(book.getCoverUrl());
        dto.setPublishYear(book.getPublishYear());
        dto.setIsbn(book.getIsbn());
        dto.setOpenLibraryKey(book.getOpenLibraryKey());
        dto.setStatus(book.getStatus() != null ? book.getStatus().name() : null);
        dto.setAuthors(book.getAuthors().stream()
                .map(Author::getName)
                .collect(Collectors.toSet()));
        dto.setGenres(book.getGenres().stream()
                .map(Genre::getName)
                .collect(Collectors.toSet()));
        dto.setReviews(book.getReviews().stream()
                .map(ReviewDto::fromEntity)
                .collect(Collectors.toList()));
        double avg = book.getReviews().stream()
                .mapToInt(Review::getRating)
                .average()
                .orElse(0.0);
        dto.setAverageRating(Math.round(avg * 10.0) / 10.0);
        return dto;
    }
}
