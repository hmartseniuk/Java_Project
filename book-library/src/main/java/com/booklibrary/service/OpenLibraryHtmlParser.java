package com.booklibrary.service;

import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class OpenLibraryHtmlParser {

    private static final String BASE_URL = "https://openlibrary.org";
    private static final int TIMEOUT_MS = 5000;

    /**
     * Fetches a longer description for a book by scraping its Open Library works page.
     * Open Library JSON API sometimes has short or missing descriptions,
     * so we enrich it via HTML parsing — similar to how TmdbHtmlParser fetches taglines.
     *
     * @param workKey e.g. "/works/OL45804W"
     * @return the description text, or null if unavailable
     */
    public String fetchDescription(String workKey) {
        if (workKey == null || workKey.isBlank()) return null;
        try {
            String url = BASE_URL + workKey;
            Document doc = Jsoup.connect(url)
                    .userAgent("Mozilla/5.0")
                    .timeout(TIMEOUT_MS)
                    .get();

            // Try the main description block
            Element descEl = doc.selectFirst("div.book-description-content");
            if (descEl != null) {
                String text = descEl.text().trim();
                if (!text.isBlank()) return text;
            }

            // Fallback: meta description
            Element meta = doc.selectFirst("meta[name=description]");
            if (meta != null) {
                String content = meta.attr("content").trim();
                if (!content.isBlank()) return content;
            }

        } catch (Exception e) {
            log.warn("Could not fetch description for {}: {}", workKey, e.getMessage());
        }
        return null;
    }

    /**
     * Fetches the first subject/genre tag shown on the Open Library page.
     */
    public String fetchFirstSubject(String workKey) {
        if (workKey == null || workKey.isBlank()) return null;
        try {
            String url = BASE_URL + workKey;
            Document doc = Jsoup.connect(url)
                    .userAgent("Mozilla/5.0")
                    .timeout(TIMEOUT_MS)
                    .get();

            Element subjectEl = doc.selectFirst("a.subject-link");
            if (subjectEl != null) {
                return subjectEl.text().trim();
            }
        } catch (Exception e) {
            log.warn("Could not fetch subject for {}: {}", workKey, e.getMessage());
        }
        return null;
    }
}
