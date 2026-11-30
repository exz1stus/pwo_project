package com.pwo.project.books;

import com.pwo.project.books.api.BookInfo;
import com.pwo.project.books.dto.BookRequest;
import com.pwo.project.books.dto.BookResponse;
import org.springframework.stereotype.Component;

/**
 * @author exz1stus
 */
@Component
public class BookMapper {

    public Book toEntity(BookRequest request) {
        return new Book(request.title(), request.author(), request.isbn(), request.publicationYear(), request.totalCopies());
    }

    public void update(Book book, BookRequest request) {
        book.update(request.title(), request.author(), request.isbn(), request.publicationYear(), request.totalCopies());
    }

    public BookResponse toResponse(Book book) {
        return new BookResponse(book.getId(), book.getTitle(), book.getAuthor(), book.getIsbn(),
                book.getPublicationYear(), book.getTotalCopies());
    }

    public BookInfo toInfo(Book book) {
        return new BookInfo(book.getId(), book.getTitle(), book.getTotalCopies());
    }
}
