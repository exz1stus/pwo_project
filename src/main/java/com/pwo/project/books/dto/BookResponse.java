package com.pwo.project.books.dto;

/**
 * @author exz1stus
 */
public record BookResponse(Long id, String title, String author, String isbn, Integer publicationYear, int totalCopies) {
}
