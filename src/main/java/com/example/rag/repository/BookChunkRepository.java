package com.example.rag.repository;

import com.example.rag.model.Book;
import com.example.rag.model.BookChunk;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for BookChunk entity.
 */
@Repository
public interface BookChunkRepository extends JpaRepository<BookChunk, String> {

    List<BookChunk> findByBook(Book book);

    List<BookChunk> findByBookId(String bookId);

    Integer countByBookId(String bookId);

    List<BookChunk> findByChapter(String chapter);

    @Query("SELECT bc FROM BookChunk bc WHERE bc.book.id = :bookId ORDER BY bc.chunkIndex")
    List<BookChunk> findChunksByBookId(@Param("bookId") String bookId);
}
