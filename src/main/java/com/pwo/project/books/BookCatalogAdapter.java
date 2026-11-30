package com.pwo.project.books;

import com.pwo.project.books.api.BookCatalog;
import com.pwo.project.books.api.BookInfo;
import com.pwo.project.common.ResourceNotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * @author exz1stus
 */
@Component
@Transactional(readOnly = true)
public class BookCatalogAdapter implements BookCatalog {

    private final BookRepository bookRepository;
    private final BookMapper bookMapper;

    public BookCatalogAdapter(BookRepository bookRepository, BookMapper bookMapper) {
        this.bookRepository = bookRepository;
        this.bookMapper = bookMapper;
    }

    @Override
    public BookInfo getBook(Long id) {
        return bookRepository.findById(id)
                .map(bookMapper::toInfo)
                .orElseThrow(() -> new ResourceNotFoundException("Book " + id + " not found"));
    }
}
