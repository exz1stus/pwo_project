package com.pwo.project.loans.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * @author s101747-pl
 */
public record LoanRequest(
        @NotNull Long bookId,
        @NotBlank @Size(max = 150) String readerName,
        @NotBlank @Email @Size(max = 255) String readerEmail,
        @NotNull LocalDate loanDate,
        @NotNull LocalDate dueDate,
        LocalDate returnDate
) {
}
