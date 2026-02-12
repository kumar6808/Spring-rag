package com.example.rag.util;

import org.springframework.stereotype.Component;

/**
 * Utility class for text processing operations.
 */
@Component
public class TextProcessor {

    private static final int WORDS_PER_TOKEN = 4;

    /**
     * Count approximate tokens in text.
     * Rough estimation: 1 token ≈ 4 words or 1 token ≈ 4 characters
     * 
     * @param text Input text
     * @return Approximate token count
     */
    public int estimateTokenCount(String text) {
        if (text == null || text.isEmpty()) {
            return 0;
        }

        // Split by whitespace and count words
        String[] words = text.trim().split("\\s+");
        return Math.max(1, (int) Math.ceil(words.length / (double) WORDS_PER_TOKEN));
    }

    /**
     * Clean text by removing extra whitespace and special characters.
     * 
     * @param text Input text
     * @return Cleaned text
     */
    public String cleanText(String text) {
        if (text == null) {
            return "";
        }

        // Remove extra whitespace
        text = text.replaceAll("\\s+", " ");

        // Trim
        return text.trim();
    }

    /**
     * Extract words from text.
     * 
     * @param text Input text
     * @return Array of words
     */
    public String[] extractWords(String text) {
        if (text == null || text.isEmpty()) {
            return new String[0];
        }

        return text.trim().split("\\s+");
    }

    /**
     * Get text snippet of specified length.
     * 
     * @param text      Input text
     * @param maxLength Maximum length of snippet
     * @return Text snippet
     */
    public String getSnippet(String text, int maxLength) {
        if (text == null || text.length() <= maxLength) {
            return text;
        }

        return text.substring(0, maxLength) + "...";
    }
}
