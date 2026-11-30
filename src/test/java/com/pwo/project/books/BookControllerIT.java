package com.pwo.project.books;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * @author exz1stus
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class BookControllerIT {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    BookRepository bookRepository;

    @Test
    void shouldCreateBook() throws Exception {
        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("The Hobbit", "9780261103344", 2)))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.title").value("The Hobbit"));
    }

    @Test
    void shouldReturnBadRequestForInvalidBody() throws Exception {
        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("", "123", -1)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnConflictForDuplicateIsbn() throws Exception {
        save("The Hobbit", "9780261103344");

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("Another book", "9780261103344", 1)))
                .andExpect(status().isConflict());
    }

    @Test
    void shouldReturnNotFoundForMissingBook() throws Exception {
        mockMvc.perform(get("/api/books/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldFilterBooksByTitle() throws Exception {
        save("The Hobbit", "9780261103344");
        save("Dune", "9780441172719");

        mockMvc.perform(get("/api/books?title=hob"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title").value("The Hobbit"));
    }

    @Test
    void shouldUpdateBook() throws Exception {
        Book book = save("The Hobbit", "9780261103344");

        mockMvc.perform(put("/api/books/" + book.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("The Hobbit, or There and Back Again", "9780261103344", 5)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("The Hobbit, or There and Back Again"))
                .andExpect(jsonPath("$.totalCopies").value(5));
    }

    @Test
    void shouldDeleteBook() throws Exception {
        Book book = save("The Hobbit", "9780261103344");

        mockMvc.perform(delete("/api/books/" + book.getId()))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/books/" + book.getId()))
                .andExpect(status().isNotFound());
    }

    private Book save(String title, String isbn) {
        return bookRepository.save(new Book(title, "J.R.R. Tolkien", isbn, 1937, 1));
    }

    private String json(String title, String isbn, int totalCopies) {
        return """
                {"title": "%s", "author": "J.R.R. Tolkien", "isbn": "%s", "publicationYear": 1937, "totalCopies": %d}
                """.formatted(title, isbn, totalCopies);
    }
}
