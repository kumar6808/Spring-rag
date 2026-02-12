package com.example.rag.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.persistence.*;

/**
 * BookChunk entity representing a text chunk from a book.
 * Each book is split into chunks for efficient embedding and retrieval.
 */
@Entity
@Table(name = "book_chunks", indexes = {
        @Index(name = "idx_book_id", columnList = "book_id"),
        @Index(name = "idx_chunk_index", columnList = "chunk_index")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookChunk {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(nullable = false)
    private Integer chunkIndex;

    @Column
    private Integer startPage;

    @Column
    private Integer endPage;

    @Column
    private String chapter;

    @Column
    private String section;

    @Column
    private Integer tokenCount;

    @Column(name = "embedding", columnDefinition = "vector(1536)")
    private String embedding;
}
