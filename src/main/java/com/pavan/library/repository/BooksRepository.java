package com.pavan.library.repository;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import com.pavan.library.entity.Books; 

public interface BooksRepository extends JpaRepository<Books, Integer> 
{
	List<Books> findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCaseOrIsbnContainingIgnoreCase(
            String title, String author, String isbn);
}
