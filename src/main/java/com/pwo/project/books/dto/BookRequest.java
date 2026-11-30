package com.pwo.project.books.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/**
 * @author exz1stus
 */
public record BookRequest(
        @NotBlank @Size(max = 255) String title,
        @NotBlank @Size(max = 150) String author,
        @NotBlank @Pattern(regexp = "\\d{13}") String isbn,
        Integer publicationYear,
        @NotNull @PositiveOrZero Integer totalCopies
) {
}
