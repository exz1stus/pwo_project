package com.pwo.project.books;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * @author exz1stus
 */
public interface BookRepository extends JpaRepository<Book, Long> {

    List<Book> findByTitleContainingIgnoreCase(String title);

    boolean existsByIsbn(String isbn);

    boolean existsByIsbnAndIdNot(String isbn, Long id);
}
