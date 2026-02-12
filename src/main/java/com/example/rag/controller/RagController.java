package com.example.rag.controller;

import com.example.rag.dto.RagQueryRequest;
import com.example.rag.dto.RagQueryResponse;
import com.example.rag.service.RagService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for RAG (Retrieval-Augmented Generation) operations.
 */
@RestController
@RequestMapping("/api/rag")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "RAG Query", description = "APIs for querying documents using RAG")
public class RagController {

    private final RagService ragService;

    /**
     * Query documents using RAG pipeline.
     * 
     * @param request Query request containing the user question
     * @return RAG response with answer and source references
     */
    @PostMapping("/query")
    @Operation(summary = "Query documents", description = "Submit a query to search and answer questions based on uploaded books")
    public ResponseEntity<RagQueryResponse> query(@RequestBody RagQueryRequest request) {
        log.info("Processing RAG query: {}", request.getQuery());

        if (request.getQuery() == null || request.getQuery().trim().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        RagQueryResponse response = ragService.queryDocuments(request);

        return ResponseEntity.ok(response);
    }

    /**
     * Health check endpoint.
     * 
     * @return Health status
     */
    @GetMapping("/health")
    @Operation(summary = "Health check", description = "Check if RAG system is operational")
    public ResponseEntity<String> health() {
        log.info("Health check requested");
        return ResponseEntity.ok("RAG system is operational");
    }
}
