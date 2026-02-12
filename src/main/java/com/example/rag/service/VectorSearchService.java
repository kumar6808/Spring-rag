package com.example.rag.service;

import com.example.rag.model.BookChunk;
import com.example.rag.repository.BookChunkRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service for semantic search using vector similarities.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class VectorSearchService {
    
    private final BookChunkRepository bookChunkRepository;
    private final EmbeddingService embeddingService;
    
    /**
     * Find similar chunks for a given query.
     * @param query Search query
     * @param topK Number of top results to return
     * @return List of similar chunks with similarity scores
     */
    public List<ChunkSimilarity> searchSimilarChunks(String query, int topK) {
        log.info("Searching for similar chunks for query: {}", query);
        
        // Generate embedding for query
        double[] queryEmbedding = embeddingService.generateEmbedding(query);
        
        // Get all chunks
        List<BookChunk> allChunks = bookChunkRepository.findAll();
        
        // Calculate similarity scores
        List<ChunkSimilarity> similarities = allChunks.stream()
            .map(chunk -> {
                try {
                    double similarity = calculateCosineSimilarity(queryEmbedding, parseEmbedding(chunk.getEmbedding()));
                    return new ChunkSimilarity(chunk, similarity);
                } catch (Exception e) {
                    log.warn("Failed to calculate similarity for chunk {}", chunk.getId());
                    return null;
                }
            })
            .filter(cs -> cs != null && cs.similarity > 0.5)  // Filter by minimum similarity threshold
            .sorted((a, b) -> Double.compare(b.similarity, a.similarity))
            .limit(topK)
            .toList();
        
        log.info("Found {} similar chunks", similarities.size());
        return similarities;
    }
    
    /**
     * Calculate cosine similarity between two vectors.
     */
    private double calculateCosineSimilarity(double[] vector1, double[] vector2) {
        if (vector1.length != vector2.length) {
            return 0.0;
        }
        
        double dotProduct = 0.0;
        double norm1 = 0.0;
        double norm2 = 0.0;
        
        for (int i = 0; i < vector1.length; i++) {
            dotProduct += vector1[i] * vector2[i];
            norm1 += vector1[i] * vector1[i];
            norm2 += vector2[i] * vector2[i];
        }
        
        if (norm1 == 0 || norm2 == 0) {
            return 0.0;
        }
        
        return dotProduct / (Math.sqrt(norm1) * Math.sqrt(norm2));
    }
    
    /**
     * Parse embedding string to double array.
     * This is a simple implementation - adjust based on your storage format.
     */
    private double[] parseEmbedding(String embeddingStr) {
        if (embeddingStr == null || embeddingStr.isEmpty()) {
            return new double[0];
        }
        
        // Placeholder - implement based on your storage format
        // For now, return empty array
        return new double[1536];  // OpenAI uses 1536-dimensional embeddings
    }
    
    /**
     * DTO for chunk similarity result.
     */
    public static class ChunkSimilarity {
        public BookChunk chunk;
        public double similarity;
        
        public ChunkSimilarity(BookChunk chunk, double similarity) {
            this.chunk = chunk;
            this.similarity = similarity;
        }
    }
}
