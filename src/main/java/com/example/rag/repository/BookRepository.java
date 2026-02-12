package com.example.rag.repository;

import com.example.rag.model.Book;
import com.example.rag.model.BookStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for Book entity.
 */
@Repository
public interface BookRepository extends JpaRepository<Book, String> {
    
    Optional<Book> findByFileName(String fileName);
    
    List<Book> findByStatus(BookStatus status);
    
    List<Book> findByTitleContainingIgnoreCase(String title);
}
