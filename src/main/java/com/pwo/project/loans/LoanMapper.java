package com.pwo.project.loans;

import com.pwo.project.loans.dto.LoanRequest;
import com.pwo.project.loans.dto.LoanResponse;
import org.springframework.stereotype.Component;

/**
 * @author s101747-pl
 */
@Component
public class LoanMapper {

    public Loan toEntity(LoanRequest request) {
        return new Loan(request.bookId(), request.readerName(), request.readerEmail(), request.loanDate(),
                request.dueDate(), request.returnDate());
    }

    public void update(Loan loan, LoanRequest request) {
        loan.update(request.bookId(), request.readerName(), request.readerEmail(), request.loanDate(),
                request.dueDate(), request.returnDate());
    }

    public LoanResponse toResponse(Loan loan) {
        return new LoanResponse(loan.getId(), loan.getBookId(), loan.getReaderName(), loan.getReaderEmail(),
                loan.getLoanDate(), loan.getDueDate(), loan.getReturnDate());
    }
}
