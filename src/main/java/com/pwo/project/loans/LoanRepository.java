package com.pwo.project.loans;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * @author s101747-pl
 */
public interface LoanRepository extends JpaRepository<Loan, Long> {

    List<Loan> findByBookId(Long bookId);

    long countByBookIdAndReturnDateIsNull(Long bookId);

    long countByBookIdAndReturnDateIsNullAndIdNot(Long bookId, Long id);
}
