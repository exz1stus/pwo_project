package com.pwo.project.loans.validation;

import com.pwo.project.books.api.BookInfo;
import com.pwo.project.common.InvalidRequestException;
import com.pwo.project.loans.dto.LoanRequest;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Runs first: inconsistent request data is reported before any business rule.
 *
 * @author s101747-pl
 */
@Component
@Order(1)
public class DateOrderValidator implements LoanValidator {

    @Override
    public void validate(LoanRequest request, BookInfo book, Long loanId) {
        if (request.dueDate().isBefore(request.loanDate())) {
            throw new InvalidRequestException("Due date must not be before loan date");
        }
        if (request.returnDate() != null && request.returnDate().isBefore(request.loanDate())) {
            throw new InvalidRequestException("Return date must not be before loan date");
        }
    }
}
