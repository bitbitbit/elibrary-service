package com.elibrary.service;

import com.elibrary.dto.BookResponse;
import com.elibrary.repository.BookRepository;
import com.elibrary.web.NotFoundException;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookService {

	private final BookRepository bookRepository;

	public BookService(BookRepository bookRepository) {
		this.bookRepository = bookRepository;
	}

	@Transactional(readOnly = true)
	public List<BookResponse> listBooks() {
		return bookRepository.findAll().stream().map(BookResponse::from).toList();
	}

	@Transactional(readOnly = true)
	public BookResponse getBook(UUID id) {
		return bookRepository.findById(id)
				.map(BookResponse::from)
				.orElseThrow(() -> new NotFoundException("Book not found: " + id));
	}
}
