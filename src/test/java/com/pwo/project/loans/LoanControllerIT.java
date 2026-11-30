package com.pwo.project.loans;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * @author s101747-pl
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class LoanControllerIT {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    LoanRepository loanRepository;

    @Test
    void shouldCreateLoan() throws Exception {
        long bookId = createBook("9780261103344", 1);

        mockMvc.perform(post("/api/loans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(bookId, "2026-12-01", "2026-12-15", null)))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.bookId").value(bookId))
                .andExpect(jsonPath("$.readerName").value("Jan Kowalski"))
                .andExpect(jsonPath("$.returnDate").doesNotExist());
    }

    @Test
    void shouldReturnBadRequestForInvalidBody() throws Exception {
        mockMvc.perform(post("/api/loans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"readerName": "", "readerEmail": "not-an-email"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.bookId").exists())
                .andExpect(jsonPath("$.fieldErrors.readerEmail").exists());
    }

    @Test
    void shouldReturnBadRequestWhenDueDateBeforeLoanDate() throws Exception {
        long bookId = createBook("9780261103344", 1);

        mockMvc.perform(post("/api/loans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(bookId, "2026-12-15", "2026-12-01", null)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReportInvalidDatesBeforeMissingCopies() throws Exception {
        long bookId = createBook("9780261103344", 1);
        saveActiveLoan(bookId);

        mockMvc.perform(post("/api/loans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(bookId, "2026-12-15", "2026-12-01", null)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnNotFoundForMissingBook() throws Exception {
        mockMvc.perform(post("/api/loans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(999L, "2026-12-01", "2026-12-15", null)))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldRejectLoanWhenNoCopiesAvailable() throws Exception {
        long bookId = createBook("9780261103344", 1);
        saveActiveLoan(bookId);

        mockMvc.perform(post("/api/loans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(bookId, "2026-12-01", "2026-12-15", null)))
                .andExpect(status().isConflict());
    }

    @Test
    void shouldReturnLoan() throws Exception {
        long bookId = createBook("9780261103344", 1);
        Loan loan = saveActiveLoan(bookId);

        mockMvc.perform(put("/api/loans/" + loan.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(bookId, "2026-12-01", "2026-12-15", "2026-12-10")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.returnDate").value("2026-12-10"));
    }

    @Test
    void shouldFilterLoansByBook() throws Exception {
        long hobbitId = createBook("9780261103344", 1);
        long duneId = createBook("9780441172719", 1);
        saveActiveLoan(hobbitId);
        saveActiveLoan(duneId);

        mockMvc.perform(get("/api/loans?bookId=" + duneId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].bookId").value(duneId));
    }

    @Test
    void shouldDeleteLoan() throws Exception {
        long bookId = createBook("9780261103344", 1);
        Loan loan = saveActiveLoan(bookId);

        mockMvc.perform(delete("/api/loans/" + loan.getId()))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/loans/" + loan.getId()))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldNotDeleteBookWithLoans() throws Exception {
        long bookId = createBook("9780261103344", 1);
        saveActiveLoan(bookId);

        mockMvc.perform(delete("/api/books/" + bookId))
                .andExpect(status().isConflict());
    }

    private long createBook(String isbn, int totalCopies) throws Exception {
        String response = mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "Book %s", "author": "J.R.R. Tolkien", "isbn": "%s", "totalCopies": %d}
                                """.formatted(isbn, isbn, totalCopies)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(response, "$.id")).longValue();
    }

    private Loan saveActiveLoan(long bookId) {
        return loanRepository.save(new Loan(bookId, "Anna Nowak", "anna@example.com",
                LocalDate.of(2026, 11, 20), LocalDate.of(2026, 12, 4), null));
    }

    private String json(long bookId, String loanDate, String dueDate, String returnDate) {
        return """
                {"bookId": %d, "readerName": "Jan Kowalski", "readerEmail": "jan@example.com",
                 "loanDate": "%s", "dueDate": "%s", "returnDate": %s}
                """.formatted(bookId, loanDate, dueDate, returnDate == null ? "null" : "\"" + returnDate + "\"");
    }
}
