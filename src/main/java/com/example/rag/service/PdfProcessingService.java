package com.example.rag.service;

import com.example.rag.model.Book;
import com.example.rag.model.BookChunk;
import com.example.rag.model.BookStatus;
import com.example.rag.repository.BookChunkRepository;
import com.example.rag.repository.BookRepository;
import com.example.rag.util.PdfExtractor;
import com.example.rag.util.TextProcessor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Service for processing PDF books and generating chunks.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class PdfProcessingService {

    private final PdfExtractor pdfExtractor;
    private final TextProcessor textProcessor;
    private final ChunkingService chunkingService;
    private final BookRepository bookRepository;
    private final BookChunkRepository bookChunkRepository;

    /**
     * Process a PDF book and generate chunks.
     * 
     * @param book Book entity to process
     * @throws IOException If PDF cannot be read
     */
    @Transactional
    public void processPdf(Book book) throws IOException {
        log.info("Starting to process PDF: {}", book.getFileName());

        try {
            // Update status to PROCESSING
            book.setStatus(BookStatus.PROCESSING);
            bookRepository.save(book);

            // Extract text from PDF
            String fullText = pdfExtractor.extractText(book.getFilePath());
            log.info("Extracted {} characters from PDF", fullText.length());

            // Get page count
            int pageCount = pdfExtractor.getPageCount(book.getFilePath());
            book.setTotalPages(pageCount);

            // Generate chunks
            List<String> chunks = chunkingService.chunkText(fullText);
            log.info("Generated {} chunks from PDF", chunks.size());

            // Save chunks to database
            List<BookChunk> bookChunks = new ArrayList<>();
            for (int i = 0; i < chunks.size(); i++) {
                String chunk = chunks.get(i);
                BookChunk bookChunk = BookChunk.builder()
                        .book(book)
                        .content(chunk)
                        .chunkIndex(i)
                        .startPage(calculateStartPage(i, chunks.size(), pageCount))
                        .endPage(calculateEndPage(i, chunks.size(), pageCount))
                        .tokenCount(chunkingService.getChunkTokenCount(chunk))
                        .build();
                bookChunks.add(bookChunk);
            }

            bookChunkRepository.saveAll(bookChunks);
            log.info("Saved {} chunks to database", bookChunks.size());

            // Update book status
            book.setStatus(BookStatus.COMPLETED);
            book.setTotalChunks(chunks.size());
            book.setProcessedAt(LocalDateTime.now());
            bookRepository.save(book);

            log.info("Successfully processed PDF: {}", book.getFileName());

        } catch (IOException e) {
            log.error("Failed to process PDF: {}", book.getFileName(), e);
            book.setStatus(BookStatus.FAILED);
            bookRepository.save(book);
            throw e;
        }
    }

    /**
     * Calculate approximate starting page for a chunk.
     */
    private Integer calculateStartPage(int chunkIndex, int totalChunks, int totalPages) {
        if (totalChunks == 0)
            return 1;
        return Math.max(1, (int) Math.floor((chunkIndex / (double) totalChunks) * totalPages) + 1);
    }

    /**
     * Calculate approximate ending page for a chunk.
     */
    private Integer calculateEndPage(int chunkIndex, int totalChunks, int totalPages) {
        if (totalChunks == 0)
            return totalPages;
        return Math.min(totalPages, (int) Math.ceil(((chunkIndex + 1) / (double) totalChunks) * totalPages));
    }
}
