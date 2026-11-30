package com.pwo.project.books;

import com.pwo.project.books.dto.BookRequest;
import com.pwo.project.books.dto.BookResponse;
import com.pwo.project.common.BusinessRuleException;
import com.pwo.project.common.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @author exz1stus
 */
@Service
@Transactional
public class BookService {

    private final BookRepository bookRepository;
    private final BookMapper bookMapper;

    public BookService(BookRepository bookRepository, BookMapper bookMapper) {
        this.bookRepository = bookRepository;
        this.bookMapper = bookMapper;
    }

    @Transactional(readOnly = true)
    public List<BookResponse> findAll(String title) {
        List<Book> books = title == null || title.isBlank()
                ? bookRepository.findAll()
                : bookRepository.findByTitleContainingIgnoreCase(title);
        return books.stream().map(bookMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public BookResponse getById(Long id) {
        return bookMapper.toResponse(findBook(id));
    }

    public BookResponse create(BookRequest request) {
        if (bookRepository.existsByIsbn(request.isbn())) {
            throw new BusinessRuleException("ISBN " + request.isbn() + " already exists");
        }
        Book book = bookRepository.save(bookMapper.toEntity(request));
        return bookMapper.toResponse(book);
    }

    public BookResponse update(Long id, BookRequest request) {
        Book book = findBook(id);
        if (bookRepository.existsByIsbnAndIdNot(request.isbn(), id)) {
            throw new BusinessRuleException("ISBN " + request.isbn() + " already exists");
        }
        bookMapper.update(book, request);
        return bookMapper.toResponse(book);
    }

    public void delete(Long id) {
        bookRepository.delete(findBook(id));
        bookRepository.flush();
    }

    private Book findBook(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book " + id + " not found"));
    }
}
