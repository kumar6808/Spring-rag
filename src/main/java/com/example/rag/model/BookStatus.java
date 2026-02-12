package com.example.rag.model;

/**
 * Status of book processing.
 */
public enum BookStatus {
    UPLOADED,           // File uploaded, waiting to be processed
    PROCESSING,         // Currently extracting text and generating embeddings
    COMPLETED,          // All chunks and embeddings generated
    FAILED              // Error during processing
}
