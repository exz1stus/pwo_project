package com.pwo.project.loans;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;

/**
 * Loans reference books only by id, so the loans module does not depend on the {@code Book} entity.
 *
 * @author s101747-pl
 */
@Entity
@Table(name = "loans")
public class Loan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long bookId;

    @Column(nullable = false)
    private String readerName;

    @Column(nullable = false)
    private String readerEmail;

    @Column(nullable = false)
    private LocalDate loanDate;

    @Column(nullable = false)
    private LocalDate dueDate;

    private LocalDate returnDate;

    protected Loan() {
    }

    public Loan(Long bookId, String readerName, String readerEmail, LocalDate loanDate, LocalDate dueDate,
                LocalDate returnDate) {
        update(bookId, readerName, readerEmail, loanDate, dueDate, returnDate);
    }

    public void update(Long bookId, String readerName, String readerEmail, LocalDate loanDate, LocalDate dueDate,
                       LocalDate returnDate) {
        this.bookId = bookId;
        this.readerName = readerName;
        this.readerEmail = readerEmail;
        this.loanDate = loanDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
    }

    public Long getId() {
        return id;
    }

    public Long getBookId() {
        return bookId;
    }

    public String getReaderName() {
        return readerName;
    }

    public String getReaderEmail() {
        return readerEmail;
    }

    public LocalDate getLoanDate() {
        return loanDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }
}
