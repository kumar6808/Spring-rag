package com.example.rag.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Response DTO for RAG query result.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RagQueryResponse {
    private String answer;
    private List<SourceReference> sources;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class SourceReference {
        private String bookTitle;
        private String bookFileName;
        private Integer startPage;
        private Integer endPage;
        private String chapter;
        private String section;
        private String excerpt;
        private Double similarity;
    }
}
