package com.example.rag.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Response DTO for book information.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookResponse {
    private String id;
    private String fileName;
    private String title;
    private String author;
    private String description;
    private Integer totalPages;
    private Integer totalChunks;
    private String status;
    private LocalDateTime uploadedAt;
    private LocalDateTime processedAt;
}
