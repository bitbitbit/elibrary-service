package com.elibrary.dto;

import com.elibrary.model.Book;
import java.util.UUID;

public record BookResponse(UUID id, String title, String author, boolean available) {

	public static BookResponse from(Book book) {
		return new BookResponse(book.getId(), book.getTitle(), book.getAuthor(), book.isAvailable());
	}
}
