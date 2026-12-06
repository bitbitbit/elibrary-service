package com.elibrary.dto;

import com.elibrary.model.BorrowRecord;
import java.time.Instant;
import java.util.UUID;

public record ActiveBorrowResponse(
		UUID id, UUID bookId, String title, String author, Instant borrowedAt) {

	public static ActiveBorrowResponse from(BorrowRecord record) {
		var book = record.getBook();
		return new ActiveBorrowResponse(
				record.getId(),
				book.getId(),
				book.getTitle(),
				book.getAuthor(),
				record.getBorrowedAt());
	}
}
