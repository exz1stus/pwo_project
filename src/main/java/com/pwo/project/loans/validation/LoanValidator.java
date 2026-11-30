package com.pwo.project.loans.validation;

import com.pwo.project.books.api.BookInfo;
import com.pwo.project.loans.dto.LoanRequest;

/**
 * A single business rule checked before a loan is saved.
 * A new rule is added as a new implementation; {@code LoanService} does not change.
 *
 * @author s101747-pl
 */
public interface LoanValidator {

    /**
     * @param request the loan data to be saved
     * @param book    the book the loan refers to
     * @param loanId  id of the loan being updated, or {@code null} when a new loan is created
     */
    void validate(LoanRequest request, BookInfo book, Long loanId);
}
