package com.example.rag.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Book entity representing a PDF book in the system.
 */
@Entity
@Table(name = "books")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Book {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    
    @Column(nullable = false, unique = true)
    private String fileName;
    
    @Column(nullable = false)
    private String title;
    
    @Column
    private String author;
    
    @Column(nullable = false)
    private String filePath;
    
    @Column
    private Integer totalPages;
    
    @Column
    private Long fileSize;
    
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private BookStatus status;
    
    @Column(nullable = false)
    private LocalDateTime uploadedAt;
    
    @Column
    private LocalDateTime processedAt;
    
    @Column
    private String description;
    
    @Column
    private Integer totalChunks;
}
