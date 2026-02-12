package com.example.rag.service;

import com.example.rag.util.TextProcessor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Service for splitting text into manageable chunks.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class ChunkingService {

    private final TextProcessor textProcessor;

    private static final int CHUNK_SIZE_WORDS = 300;
    private static final int OVERLAP_WORDS = 50;

    /**
     * Split text into chunks with overlap.
     * 
     * @param text Full text to chunk
     * @return List of text chunks
     */
    public List<String> chunkText(String text) {
        return chunkText(text, CHUNK_SIZE_WORDS, OVERLAP_WORDS);
    }

    /**
     * Split text into chunks with specified size and overlap.
     * 
     * @param text           Full text to chunk
     * @param chunkSizeWords Target chunk size in words
     * @param overlapWords   Number of overlapping words between chunks
     * @return List of text chunks
     */
    public List<String> chunkText(String text, int chunkSizeWords, int overlapWords) {
        if (text == null || text.isEmpty()) {
            return new ArrayList<>();
        }

        String cleanedText = textProcessor.cleanText(text);
        String[] words = textProcessor.extractWords(cleanedText);

        List<String> chunks = new ArrayList<>();

        if (words.length <= chunkSizeWords) {
            chunks.add(cleanedText);
            return chunks;
        }

        // Create chunks with overlap
        for (int i = 0; i < words.length; i += (chunkSizeWords - overlapWords)) {
            int endIndex = Math.min(i + chunkSizeWords, words.length);
            String chunk = String.join(" ", java.util.Arrays.copyOfRange(words, i, endIndex));
            chunks.add(chunk.trim());

            // If we've reached the end, break
            if (endIndex == words.length) {
                break;
            }
        }

        log.info("Text split into {} chunks (chunk size: {} words, overlap: {} words)",
                chunks.size(), chunkSizeWords, overlapWords);

        return chunks;
    }

    /**
     * Get token count for a chunk.
     * 
     * @param chunk Text chunk
     * @return Estimated token count
     */
    public int getChunkTokenCount(String chunk) {
        return textProcessor.estimateTokenCount(chunk);
    }
}
