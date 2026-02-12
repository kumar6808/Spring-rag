package com.example.rag.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for uploading a new book.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookUploadRequest {
    private String fileName;
    private String title;
    private String author;
    private String description;
}
