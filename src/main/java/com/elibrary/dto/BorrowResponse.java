package com.elibrary.dto;

import com.elibrary.model.BorrowRecord;
import java.time.Instant;
import java.util.UUID;

public record BorrowResponse(UUID id, UUID bookId, String userId, Instant borrowedAt) {

	public static BorrowResponse from(BorrowRecord record) {
		return new BorrowResponse(
				record.getId(),
				record.getBook().getId(),
				record.getUserId(),
				record.getBorrowedAt());
	}
}
