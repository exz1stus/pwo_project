package com.pwo.project.loans.validation;

import com.pwo.project.books.api.BookInfo;
import com.pwo.project.common.BusinessRuleException;
import com.pwo.project.loans.LoanRepository;
import com.pwo.project.loans.dto.LoanRequest;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * An active loan (without a return date) occupies one copy of the book.
 *
 * @author s101747-pl
 */
@Component
@Order(2)
public class CopyAvailabilityValidator implements LoanValidator {

    private final LoanRepository loanRepository;

    public CopyAvailabilityValidator(LoanRepository loanRepository) {
        this.loanRepository = loanRepository;
    }

    @Override
    public void validate(LoanRequest request, BookInfo book, Long loanId) {
        if (request.returnDate() != null) {
            return;
        }
        if (countOtherActiveLoans(book.id(), loanId) >= book.totalCopies()) {
            throw new BusinessRuleException("No free copies of book " + book.id());
        }
    }

    private long countOtherActiveLoans(Long bookId, Long loanId) {
        return loanId == null
                ? loanRepository.countByBookIdAndReturnDateIsNull(bookId)
                : loanRepository.countByBookIdAndReturnDateIsNullAndIdNot(bookId, loanId);
    }
}
