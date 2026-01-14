package com.pavan.library.controller;

import com.pavan.library.entity.Books;
import com.pavan.library.service.BooksService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/books")
public class BooksController {

    @Autowired private BooksService booksService;

    @GetMapping
    public List<Books> list(
        @RequestParam(value = "q", required = false)
        @Size(max = 100, message = "q must be ≤ 100 chars") String q
    ) {
        return booksService.search(q);
    }
    @GetMapping("/list")
    public List<Books> all()
    {
    	return booksService.getAllBooks();
    }
    
    @GetMapping("/{id}")
    public Books get(@PathVariable @Min(1) int id) {
        return booksService.getBookById(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Books add(@RequestBody @Valid Books books) {
        return booksService.addBook(books);
    }
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Books update(@PathVariable @Min(1) int id, @RequestBody @Valid Books books) {
        return booksService.updateBook(id, books);
    }
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable @Min(1) int id) {
        booksService.deleteBook(id);
    }
}
