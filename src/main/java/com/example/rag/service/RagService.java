package com.example.rag.service;

import com.example.rag.dto.RagQueryRequest;
import com.example.rag.dto.RagQueryResponse;
import com.example.rag.model.BookChunk;
import com.example.rag.util.TextProcessor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.ChatClient;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * RAG (Retrieval-Augmented Generation) orchestration service.
 * Coordinates document retrieval and LLM-based response generation.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class RagService {

    private final VectorSearchService vectorSearchService;
    private final ChatClient chatClient;
    private final TextProcessor textProcessor;

    /**
     * Process a user query using RAG pipeline.
     * 
     * @param request User query request
     * @return RAG response with answer and sources
     */
    public RagQueryResponse queryDocuments(RagQueryRequest request) {
        log.info("Processing RAG query: {}", request.getQuery());

        int topK = request.getTopK();

        // Step 1: Retrieve relevant chunks
        List<VectorSearchService.ChunkSimilarity> similarChunks = vectorSearchService
                .searchSimilarChunks(request.getQuery(), topK);

        log.info("Retrieved {} relevant chunks", similarChunks.size());

        if (similarChunks.isEmpty()) {
            return RagQueryResponse.builder()
                    .answer("I could not find any relevant information in the documents to answer your query.")
                    .sources(new ArrayList<>())
                    .build();
        }

        // Step 2: Build context from retrieved chunks
        String context = buildContext(similarChunks);

        // Step 3: Generate prompt with context
        String prompt = buildPrompt(request.getQuery(), context);

        // Step 4: Call LLM
        String answer = callLLM(prompt);

        // Step 5: Build source references
        List<RagQueryResponse.SourceReference> sources = buildSourceReferences(similarChunks);

        log.info("RAG query completed successfully");

        return RagQueryResponse.builder()
                .answer(answer)
                .sources(sources)
                .build();
    }

    /**
     * Build context from retrieved chunks.
     */
    private String buildContext(List<VectorSearchService.ChunkSimilarity> chunks) {
        return chunks.stream()
                .map(cs -> "Document excerpt (Page " + cs.chunk.getStartPage() + "-" + cs.chunk.getEndPage() + "):\n"
                        + textProcessor.getSnippet(cs.chunk.getContent(), 500))
                .collect(Collectors.joining("\n\n---\n\n"));
    }

    /**
     * Build prompt for LLM with context and query.
     */
    private String buildPrompt(String query, String context) {
        return """
                Based on the following document excerpts, answer the user's question.
                If the answer is not found in the documents, say "I don't have enough information in the documents to answer this question."

                Document Context:
                %s

                User Question: %s

                Answer:"""
                .formatted(context, query);
    }

    /**
     * Call LLM to generate response.
     */
    private String callLLM(String prompt) {
        log.debug("Calling LLM with prompt");

        try {
            var response = chatClient.call(new Prompt(new UserMessage(prompt)));
            return response.getResult().getOutput().getContent();
        } catch (Exception e) {
            log.error("Failed to call LLM", e);
            return "Error generating response from LLM.";
        }
    }

    /**
     * Build source references from retrieved chunks.
     */
    private List<RagQueryResponse.SourceReference> buildSourceReferences(
            List<VectorSearchService.ChunkSimilarity> chunks) {
        return chunks.stream()
                .map(cs -> RagQueryResponse.SourceReference.builder()
                        .bookTitle(cs.chunk.getBook().getTitle())
                        .bookFileName(cs.chunk.getBook().getFileName())
                        .startPage(cs.chunk.getStartPage())
                        .endPage(cs.chunk.getEndPage())
                        .chapter(cs.chunk.getChapter())
                        .section(cs.chunk.getSection())
                        .excerpt(textProcessor.getSnippet(cs.chunk.getContent(), 200))
                        .similarity(Math.round(cs.similarity * 1000.0) / 1000.0)
                        .build())
                .toList();
    }
}
