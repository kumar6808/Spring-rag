package com.example.rag.controller;

import com.example.rag.dto.BookResponse;
import com.example.rag.dto.BookUploadRequest;
import com.example.rag.model.BookStatus;
import com.example.rag.service.BookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for book management operations.
 */
@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Book Management", description = "APIs for uploading and managing PDF books")
public class BookController {

    private final BookService bookService;

    /**
     * Upload a new book.
     * 
     * @param request Book upload request containing title, author, file path
     * @return Book response
     */
    @PostMapping("/upload")
    @Operation(summary = "Upload a new book", description = "Upload a PDF book from the specified file path")
    public ResponseEntity<BookResponse> uploadBook(@RequestBody BookUploadRequest request) {
        log.info("Uploading book: {}", request.getTitle());

        var book = bookService.uploadBook(
                request.getTitle(),
                request.getAuthor(),
                request.getFileName(), // Using fileName as filePath for now
                request.getDescription());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(bookService.getBook(book.getId()));
    }

    /**
     * Process a book (extract text, chunks, embeddings).
     * 
     * @param bookId ID of the book to process
     * @return Success message
     */
    @PostMapping("/{bookId}/process")
    @Operation(summary = "Process a book", description = "Extract text, generate chunks, and embeddings for a book")
    public ResponseEntity<String> processBook(@PathVariable String bookId) {
        log.info("Processing book: {}", bookId);

        bookService.processBook(bookId);

        return ResponseEntity.ok("Book processing started for ID: " + bookId);
    }

    /**
     * Get all books.
     * 
     * @return List of all books
     */
    @GetMapping
    @Operation(summary = "Get all books", description = "Retrieve all uploaded books")
    public ResponseEntity<List<BookResponse>> getAllBooks() {
        log.info("Fetching all books");

        List<BookResponse> books = bookService.getAllBooks();

        return ResponseEntity.ok(books);
    }

    /**
     * Get a specific book by ID.
     * 
     * @param bookId Book ID
     * @return Book details
     */
    @GetMapping("/{bookId}")
    @Operation(summary = "Get book details", description = "Retrieve details of a specific book")
    public ResponseEntity<BookResponse> getBook(@PathVariable String bookId) {
        log.info("Fetching book: {}", bookId);

        BookResponse book = bookService.getBook(bookId);

        return ResponseEntity.ok(book);
    }

    /**
     * Delete a book.
     * 
     * @param bookId Book ID
     * @return Success message
     */
    @DeleteMapping("/{bookId}")
    @Operation(summary = "Delete a book", description = "Delete a book and all associated chunks")
    public ResponseEntity<String> deleteBook(@PathVariable String bookId) {
        log.info("Deleting book: {}", bookId);

        bookService.deleteBook(bookId);

        return ResponseEntity.ok("Book deleted successfully: " + bookId);
    }

    /**
     * Search books by title.
     * 
     * @param title Search term
     * @return List of matching books
     */
    @GetMapping("/search")
    @Operation(summary = "Search books", description = "Search books by title")
    public ResponseEntity<List<BookResponse>> searchBooks(@RequestParam String title) {
        log.info("Searching books: {}", title);

        List<BookResponse> books = bookService.searchBooks(title);

        return ResponseEntity.ok(books);
    }

    /**
     * Get books by status.
     * 
     * @param status Book status (UPLOADED, PROCESSING, COMPLETED, FAILED)
     * @return List of books with given status
     */
    @GetMapping("/status/{status}")
    @Operation(summary = "Get books by status", description = "Retrieve books filtered by processing status")
    public ResponseEntity<List<BookResponse>> getBooksByStatus(@PathVariable String status) {
        log.info("Fetching books with status: {}", status);

        BookStatus bookStatus = BookStatus.valueOf(status.toUpperCase());
        List<BookResponse> books = bookService.getBooksByStatus(bookStatus);

        return ResponseEntity.ok(books);
    }
}
