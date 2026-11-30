package com.pwo.project.loans;

import com.pwo.project.books.api.BookCatalog;
import com.pwo.project.books.api.BookInfo;
import com.pwo.project.common.ResourceNotFoundException;
import com.pwo.project.loans.dto.LoanRequest;
import com.pwo.project.loans.dto.LoanResponse;
import com.pwo.project.loans.validation.LoanValidator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @author s101747-pl
 */
@Service
@Transactional
public class LoanService {

    private final BookCatalog bookCatalog;
    private final LoanRepository loanRepository;
    private final LoanMapper loanMapper;
    private final List<LoanValidator> loanValidators;

    public LoanService(BookCatalog bookCatalog, LoanRepository loanRepository, LoanMapper loanMapper,
                       List<LoanValidator> loanValidators) {
        this.bookCatalog = bookCatalog;
        this.loanRepository = loanRepository;
        this.loanMapper = loanMapper;
        this.loanValidators = loanValidators;
    }

    @Transactional(readOnly = true)
    public List<LoanResponse> findAll(Long bookId) {
        List<Loan> loans = bookId == null
                ? loanRepository.findAll()
                : loanRepository.findByBookId(bookId);
        return loans.stream().map(loanMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public LoanResponse getById(Long id) {
        return loanMapper.toResponse(findLoan(id));
    }

    public LoanResponse create(LoanRequest request) {
        validate(request, null);
        Loan loan = loanRepository.save(loanMapper.toEntity(request));
        return loanMapper.toResponse(loan);
    }

    public LoanResponse update(Long id, LoanRequest request) {
        Loan loan = findLoan(id);
        validate(request, id);
        loanMapper.update(loan, request);
        return loanMapper.toResponse(loan);
    }

    public void delete(Long id) {
        loanRepository.delete(findLoan(id));
    }

    private void validate(LoanRequest request, Long loanId) {
        BookInfo book = bookCatalog.getBook(request.bookId());
        loanValidators.forEach(validator -> validator.validate(request, book, loanId));
    }

    private Loan findLoan(Long id) {
        return loanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Loan " + id + " not found"));
    }
}
