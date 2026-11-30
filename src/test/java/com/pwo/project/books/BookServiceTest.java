package com.pwo.project.books;

import com.pwo.project.books.dto.BookRequest;
import com.pwo.project.books.dto.BookResponse;
import com.pwo.project.common.BusinessRuleException;
import com.pwo.project.common.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

/**
 * @author exz1stus
 */
@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    BookRepository bookRepository;

    BookService bookService;

    BookRequest request = new BookRequest("The Hobbit", "J.R.R. Tolkien", "9780261103344", 1937, 2);

    @BeforeEach
    void setUp() {
        bookService = new BookService(bookRepository, new BookMapper());
    }

    @Test
    void shouldCreateBook() {
        given(bookRepository.existsByIsbn("9780261103344")).willReturn(false);
        given(bookRepository.save(any(Book.class))).willAnswer(inv -> inv.getArgument(0));

        BookResponse response = bookService.create(request);

        assertThat(response.title()).isEqualTo("The Hobbit");
        assertThat(response.totalCopies()).isEqualTo(2);
    }

    @Test
    void shouldRejectDuplicateIsbnOnCreate() {
        given(bookRepository.existsByIsbn("9780261103344")).willReturn(true);

        assertThatThrownBy(() -> bookService.create(request)).isInstanceOf(BusinessRuleException.class);
        then(bookRepository).should(never()).save(any());
    }

    @Test
    void shouldRejectDuplicateIsbnOnUpdate() {
        Book book = new Book("Dune", "Frank Herbert", "9780441172719", 1965, 1);
        given(bookRepository.findById(1L)).willReturn(Optional.of(book));
        given(bookRepository.existsByIsbnAndIdNot("9780261103344", 1L)).willReturn(true);

        assertThatThrownBy(() -> bookService.update(1L, request)).isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void shouldThrowNotFoundWhenBookMissing() {
        given(bookRepository.findById(1L)).willReturn(Optional.empty());

        assertThatThrownBy(() -> bookService.getById(1L)).isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void shouldNotDeleteMissingBook() {
        given(bookRepository.findById(1L)).willReturn(Optional.empty());

        assertThatThrownBy(() -> bookService.delete(1L)).isInstanceOf(ResourceNotFoundException.class);
        then(bookRepository).should(never()).delete(any());
    }
}
