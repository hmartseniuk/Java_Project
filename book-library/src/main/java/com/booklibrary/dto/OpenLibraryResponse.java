package com.booklibrary.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class OpenLibraryResponse {

    // Search response wrapper
    private List<OpenLibraryBook> docs;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class OpenLibraryBook {

        private String key; // e.g. "/works/OL45804W"

        private String title;

        @JsonProperty("author_name")
        private List<String> authorName;

        @JsonProperty("cover_i")
        private Long coverId;

        @JsonProperty("first_publish_year")
        private Integer firstPublishYear;

        private List<String> subject;

        private List<String> isbn;

        @JsonProperty("ratings_average")
        private Double ratingsAverage;

        public String getCoverUrl() {
            if (coverId != null) {
                return "https://covers.openlibrary.org/b/id/" + coverId + "-M.jpg";
            }
            return null;
        }

        public String getFirstIsbn() {
            if (isbn != null && !isbn.isEmpty()) {
                return isbn.get(0);
            }
            return null;
        }
    }
}
