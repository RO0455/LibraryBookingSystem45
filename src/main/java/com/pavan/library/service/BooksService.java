package com.pavan.library.service;
import java.util.List;
import com.pavan.library.entity.Books;

public interface BooksService 
{
	public Books addBook(Books books);
	public Books updateBook(int id,Books books);
	public void deleteBook(int id);
	public Books getBookById(int id);
	public List<Books> getAllBooks();
	public List<Books> search(String q);
}
