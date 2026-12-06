package com.elibrary.controller;

import com.elibrary.dto.BookResponse;
import com.elibrary.dto.BookSummaryResponse;
import com.elibrary.service.BookService;
import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/books")
public class BookController {

	private final BookService bookService;

	public BookController(BookService bookService) {
		this.bookService = bookService;
	}

	@GetMapping
	public List<BookSummaryResponse> listBooks() {
		return bookService.listBooks();
	}

	@GetMapping("/{id}")
	public BookResponse getBook(@PathVariable UUID id) {
		return bookService.getBook(id);
	}
}
