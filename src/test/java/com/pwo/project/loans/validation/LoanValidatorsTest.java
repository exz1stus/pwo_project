package com.pwo.project.loans.validation;

import com.pwo.project.books.api.BookInfo;
import com.pwo.project.common.BusinessRuleException;
import com.pwo.project.common.InvalidRequestException;
import com.pwo.project.loans.LoanRepository;
import com.pwo.project.loans.dto.LoanRequest;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

/**
 * @author s101747-pl
 */
class LoanValidatorsTest {

    static final LocalDate LOAN_DATE = LocalDate.of(2026, 12, 1);

    static final BookInfo BOOK = new BookInfo(1L, "The Hobbit", 2);

    static LoanRequest request(LocalDate dueDate, LocalDate returnDate) {
        return new LoanRequest(1L, "Jan Kowalski", "jan@example.com", LOAN_DATE, dueDate, returnDate);
    }

    @Nested
    class DateOrder {

        DateOrderValidator validator = new DateOrderValidator();

        @ParameterizedTest
        @CsvSource({
                "2026-12-15, ",
                "2026-12-01, ",
                "2026-12-15, 2026-12-01",
                "2026-12-15, 2026-12-20"
        })
        void shouldAcceptDatesInOrder(LocalDate dueDate, LocalDate returnDate) {
            assertThatCode(() -> validator.validate(request(dueDate, returnDate), BOOK, null))
                    .doesNotThrowAnyException();
        }

        @ParameterizedTest
        @CsvSource({
                "2026-11-30, ",
                "2026-12-15, 2026-11-30"
        })
        void shouldRejectDatesBeforeLoanDate(LocalDate dueDate, LocalDate returnDate) {
            assertThatThrownBy(() -> validator.validate(request(dueDate, returnDate), BOOK, null))
                    .isInstanceOf(InvalidRequestException.class);
        }
    }

    @Nested
    @ExtendWith(MockitoExtension.class)
    class CopyAvailability {

        @Mock
        LoanRepository loanRepository;

        LoanRequest activeLoan = request(LocalDate.of(2026, 12, 15), null);

        @Test
        void shouldAcceptNewLoanWhenCopyIsFree() {
            given(loanRepository.countByBookIdAndReturnDateIsNull(1L)).willReturn(1L);

            assertThatCode(() -> validator().validate(activeLoan, BOOK, null)).doesNotThrowAnyException();
        }

        @Test
        void shouldRejectNewLoanWhenNoCopiesAvailable() {
            given(loanRepository.countByBookIdAndReturnDateIsNull(1L)).willReturn(2L);

            assertThatThrownBy(() -> validator().validate(activeLoan, BOOK, null))
                    .isInstanceOf(BusinessRuleException.class);
        }

        @Test
        void shouldNotCountUpdatedLoanAgainstItself() {
            given(loanRepository.countByBookIdAndReturnDateIsNullAndIdNot(1L, 7L)).willReturn(1L);

            assertThatCode(() -> validator().validate(activeLoan, BOOK, 7L)).doesNotThrowAnyException();
        }

        @Test
        void shouldSkipCheckForReturnedLoan() {
            LoanRequest returnedLoan = request(LocalDate.of(2026, 12, 15), LocalDate.of(2026, 12, 10));

            assertThatCode(() -> validator().validate(returnedLoan, BOOK, null)).doesNotThrowAnyException();
            then(loanRepository).should(never()).countByBookIdAndReturnDateIsNull(1L);
        }

        CopyAvailabilityValidator validator() {
            return new CopyAvailabilityValidator(loanRepository);
        }
    }
}
