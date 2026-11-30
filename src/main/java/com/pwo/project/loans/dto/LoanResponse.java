package com.pwo.project.loans.dto;

import java.time.LocalDate;

/**
 * @author s101747-pl
 */
public record LoanResponse(Long id, Long bookId, String readerName, String readerEmail, LocalDate loanDate,
                           LocalDate dueDate, LocalDate returnDate) {
}
