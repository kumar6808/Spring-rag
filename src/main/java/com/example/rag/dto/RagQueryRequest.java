package com.example.rag.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for RAG query.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RagQueryRequest {
    private String query;
    private Integer topK;
    
    public Integer getTopK() {
        return topK != null ? topK : 5;
    }
}
