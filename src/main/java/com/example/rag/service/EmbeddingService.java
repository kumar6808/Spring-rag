package com.example.rag.service;

import com.example.rag.model.Book;
import com.example.rag.model.BookChunk;
import com.example.rag.repository.BookChunkRepository;
import com.example.rag.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.embedding.EmbeddingClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service for generating and managing embeddings for book chunks.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class EmbeddingService {

    private final EmbeddingClient embeddingClient;
    private final BookChunkRepository bookChunkRepository;
    private final BookRepository bookRepository;

    /**
     * Generate embeddings for all chunks of a book.
     * 
     * @param bookId ID of the book
     */
    @Transactional
    public void generateEmbeddingsForBook(String bookId) {
        log.info("Generating embeddings for book: {}", bookId);

        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Book not found: " + bookId));

        List<BookChunk> chunks = bookChunkRepository.findChunksByBookId(bookId);
        log.info("Processing {} chunks for embeddings", chunks.size());

        for (int i = 0; i < chunks.size(); i++) {
            BookChunk chunk = chunks.get(i);

            try {
                // Generate embedding
                var embedding = embeddingClient.embed(chunk.getContent());

                // Store embedding (as JSON string representation of the vector)
                chunk.setEmbedding(embedding.toString());
                bookChunkRepository.save(chunk);

                if ((i + 1) % 10 == 0) {
                    log.info("Generated embeddings for {}/{} chunks", i + 1, chunks.size());
                }

            } catch (Exception e) {
                log.error("Failed to generate embedding for chunk {}", chunk.getId(), e);
            }
        }

        log.info("Completed generating embeddings for book: {}", bookId);
    }

    /**
     * Generate embedding for a single text query.
     * 
     * @param text Query text
     * @return Embedding vector
     */
    public double[] generateEmbedding(String text) {
        var embedding = embeddingClient.embed(text);
        return embedding.stream().mapToDouble(Double::doubleValue).toArray();
    }
}
