package com.elibrary.dto;

import com.elibrary.model.Book;
import java.util.UUID;

public record BookSummaryResponse(UUID id, String title) {

	public static BookSummaryResponse from(Book book) {
		return new BookSummaryResponse(book.getId(), book.getTitle());
	}
}
