package com.pwo.project.loans;

import com.pwo.project.books.api.BookCatalog;
import com.pwo.project.books.api.BookInfo;
import com.pwo.project.common.BusinessRuleException;
import com.pwo.project.common.ResourceNotFoundException;
import com.pwo.project.loans.dto.LoanRequest;
import com.pwo.project.loans.dto.LoanResponse;
import com.pwo.project.loans.validation.LoanValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.never;

/**
 * @author s101747-pl
 */
@ExtendWith(MockitoExtension.class)
class LoanServiceTest {

    @Mock
    BookCatalog bookCatalog;

    @Mock
    LoanRepository loanRepository;

    @Mock
    LoanValidator loanValidator;

    LoanService loanService;

    BookInfo book = new BookInfo(1L, "The Hobbit", 1);

    LoanRequest request = new LoanRequest(1L, "Jan Kowalski", "jan@example.com",
            LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 15), null);

    @BeforeEach
    void setUp() {
        loanService = new LoanService(bookCatalog, loanRepository, new LoanMapper(), List.of(loanValidator));
    }

    @Test
    void shouldCreateLoan() {
        given(bookCatalog.getBook(1L)).willReturn(book);
        given(loanRepository.save(any(Loan.class))).willAnswer(inv -> inv.getArgument(0));

        LoanResponse response = loanService.create(request);

        assertThat(response.bookId()).isEqualTo(1L);
        assertThat(response.readerName()).isEqualTo("Jan Kowalski");
        assertThat(response.returnDate()).isNull();
        then(loanValidator).should().validate(request, book, null);
    }

    @Test
    void shouldNotSaveLoanWhenBookMissing() {
        given(bookCatalog.getBook(1L)).willThrow(new ResourceNotFoundException("Book 1 not found"));

        assertThatThrownBy(() -> loanService.create(request)).isInstanceOf(ResourceNotFoundException.class);
        then(loanRepository).should(never()).save(any());
    }

    @Test
    void shouldNotSaveLoanWhenValidatorFails() {
        given(bookCatalog.getBook(1L)).willReturn(book);
        willThrow(new BusinessRuleException("No free copies of book 1"))
                .given(loanValidator).validate(request, book, null);

        assertThatThrownBy(() -> loanService.create(request)).isInstanceOf(BusinessRuleException.class);
        then(loanRepository).should(never()).save(any());
    }

    @Test
    void shouldValidateUpdatedLoanWithItsId() {
        Loan loan = new Loan(1L, "Jan Kowalski", "jan@example.com",
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 15), null);
        LoanRequest returnRequest = new LoanRequest(1L, "Jan Kowalski", "jan@example.com",
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 15), LocalDate.of(2026, 12, 10));
        given(loanRepository.findById(7L)).willReturn(Optional.of(loan));
        given(bookCatalog.getBook(1L)).willReturn(book);

        LoanResponse response = loanService.update(7L, returnRequest);

        assertThat(response.returnDate()).isEqualTo(LocalDate.of(2026, 12, 10));
        then(loanValidator).should().validate(returnRequest, book, 7L);
    }

    @Test
    void shouldThrowNotFoundWhenLoanMissing() {
        given(loanRepository.findById(1L)).willReturn(Optional.empty());

        assertThatThrownBy(() -> loanService.getById(1L)).isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void shouldNotDeleteMissingLoan() {
        given(loanRepository.findById(1L)).willReturn(Optional.empty());

        assertThatThrownBy(() -> loanService.delete(1L)).isInstanceOf(ResourceNotFoundException.class);
        then(loanRepository).should(never()).delete(any());
    }
}
