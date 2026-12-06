package com.elibrary.service;

import com.elibrary.dto.ActiveBorrowResponse;
import com.elibrary.dto.BorrowResponse;
import com.elibrary.model.BorrowRecord;
import com.elibrary.repository.BookRepository;
import com.elibrary.repository.BorrowRecordRepository;
import com.elibrary.web.ConflictException;
import com.elibrary.web.NotFoundException;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BorrowRecordService {

	private final BookRepository bookRepository;
	private final BorrowRecordRepository borrowRecordRepository;

	public BorrowRecordService(BookRepository bookRepository, BorrowRecordRepository borrowRecordRepository) {
		this.bookRepository = bookRepository;
		this.borrowRecordRepository = borrowRecordRepository;
	}

	@Transactional
	public BorrowResponse borrow(String userId, UUID bookId) {
		var book = bookRepository.findById(bookId)
				.orElseThrow(() -> new NotFoundException("Book not found: " + bookId));

		if (borrowRecordRepository.findByUserIdAndBook_IdAndReturnedAtIsNull(userId, bookId).isPresent()) {
			throw new ConflictException("User already has an active borrow for book: " + bookId);
		}

		if (!book.isAvailable()) {
			throw new ConflictException("Book is not available: " + bookId);
		}

		var record = new BorrowRecord(UUID.randomUUID(), book, userId, Instant.now());
		book.setAvailable(false);
		borrowRecordRepository.save(record);

		return BorrowResponse.from(record);
	}

	@Transactional
	public void returnBook(String userId, UUID bookId) {
		var record = borrowRecordRepository
				.findByUserIdAndBook_IdAndReturnedAtIsNull(userId, bookId)
				.orElseThrow(() -> new NotFoundException(
						"No active borrow for user " + userId + " and book " + bookId));

		record.markReturned(Instant.now());
		record.getBook().setAvailable(true);
	}

	@Transactional(readOnly = true)
	public List<ActiveBorrowResponse> listActiveBorrows(String userId) {
		return borrowRecordRepository.findActiveByUserId(userId).stream()
				.map(ActiveBorrowResponse::from)
				.toList();
	}
}
