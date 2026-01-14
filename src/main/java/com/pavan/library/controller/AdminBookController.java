package com.pavan.library.controller;

import com.pavan.library.entity.Books;
import com.pavan.library.repository.BooksRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/books")
@PreAuthorize("hasRole('ADMIN')")
public class AdminBookController {

    private final BooksRepository booksRepository;

    public AdminBookController(BooksRepository booksRepository) {
        this.booksRepository = booksRepository;
    }

    // 📚 Get all books
    @GetMapping
    public List<Books> getAllBooks() {
        return booksRepository.findAll();
    }

    // ➕ Add new book
    @PostMapping
    public Books addBook(@RequestBody Books book) {
        book.setAvailable(true); // default available
        return booksRepository.save(book);
    }

    // ✏️ Update book
    @PutMapping("/{id}")
    public Books updateBook(
            @PathVariable int id,
            @RequestBody Books updated) {

        Books existing = booksRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Book not found"));

        existing.setTitle(updated.getTitle());
        existing.setAuthor(updated.getAuthor());
        existing.setIsbn(updated.getIsbn());

        return booksRepository.save(existing);
    }

    // ❌ Delete book (optional)
    @DeleteMapping("/{id}")
    public void deleteBook(@PathVariable int id) {
        booksRepository.deleteById(id);
    }
}
