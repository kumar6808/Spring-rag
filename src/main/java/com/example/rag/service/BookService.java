package com.example.rag.service;

import com.example.rag.dto.BookResponse;
import com.example.rag.model.Book;
import com.example.rag.model.BookStatus;
import com.example.rag.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for managing book uploads and lifecycle.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class BookService {

    private final BookRepository bookRepository;
    private final PdfProcessingService pdfProcessingService;
    private final EmbeddingService embeddingService;

    /**
     * Upload and register a new book.
     * 
     * @param title       Book title
     * @param author      Book author
     * @param filePath    Path to PDF file
     * @param description Book description
     * @return Saved book entity
     */
    @Transactional
    public Book uploadBook(String title, String author, String filePath, String description) {
        log.info("Uploading book: {} by {}", title, author);

        // Validate file exists
        File file = new File(filePath);
        if (!file.exists()) {
            throw new RuntimeException("PDF file not found: " + filePath);
        }

        // Check if book already exists
        String fileName = file.getName();
        if (bookRepository.findByFileName(fileName).isPresent()) {
            throw new RuntimeException("Book already exists: " + fileName);
        }

        // Create and save book entity
        Book book = Book.builder()
                .fileName(fileName)
                .title(title)
                .author(author)
                .filePath(filePath)
                .description(description)
                .status(BookStatus.UPLOADED)
                .uploadedAt(LocalDateTime.now())
                .fileSize(file.length())
                .build();

        book = bookRepository.save(book);
        log.info("Book registered with ID: {}", book.getId());

        return book;
    }

    /**
     * Process an uploaded book (extract text, generate chunks and embeddings).
     * 
     * @param bookId ID of the book to process
     */
    @Transactional
    public void processBook(String bookId) {
        log.info("Processing book: {}", bookId);

        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Book not found: " + bookId));

        try {
            // Extract text and generate chunks
            pdfProcessingService.processPdf(book);

            // Generate embeddings for chunks
            embeddingService.generateEmbeddingsForBook(bookId);

            log.info("Book processing completed: {}", bookId);

        } catch (Exception e) {
            log.error("Error processing book: {}", bookId, e);
            book.setStatus(BookStatus.FAILED);
            bookRepository.save(book);
            throw new RuntimeException("Failed to process book: " + e.getMessage());
        }
    }

    /**
     * Get all books.
     * 
     * @return List of all books
     */
    public List<BookResponse> getAllBooks() {
        return bookRepository.findAll().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get a specific book by ID.
     * 
     * @param bookId Book ID
     * @return Book response
     */
    public BookResponse getBook(String bookId) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Book not found: " + bookId));
        return convertToResponse(book);
    }

    /**
     * Delete a book and all associated chunks.
     * 
     * @param bookId Book ID
     */
    @Transactional
    public void deleteBook(String bookId) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Book not found: " + bookId));

        log.info("Deleting book: {}", bookId);
        bookRepository.delete(book);
    }

    /**
     * Search books by title.
     * 
     * @param title Search term
     * @return List of matching books
     */
    public List<BookResponse> searchBooks(String title) {
        return bookRepository.findByTitleContainingIgnoreCase(title).stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get books by status.
     * 
     * @param status Book status
     * @return List of books with given status
     */
    public List<BookResponse> getBooksByStatus(BookStatus status) {
        return bookRepository.findByStatus(status).stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Convert Book entity to BookResponse DTO.
     */
    private BookResponse convertToResponse(Book book) {
        return BookResponse.builder()
                .id(book.getId())
                .fileName(book.getFileName())
                .title(book.getTitle())
                .author(book.getAuthor())
                .description(book.getDescription())
                .totalPages(book.getTotalPages())
                .totalChunks(book.getTotalChunks())
                .status(book.getStatus().toString())
                .uploadedAt(book.getUploadedAt())
                .processedAt(book.getProcessedAt())
                .build();
    }
}
