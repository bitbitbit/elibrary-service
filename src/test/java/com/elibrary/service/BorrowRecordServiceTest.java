package com.elibrary.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.elibrary.repository.BookRepository;
import com.elibrary.support.PostgresIntegrationTest;
import com.elibrary.web.ConflictException;
import com.elibrary.web.NotFoundException;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class BorrowRecordServiceTest extends PostgresIntegrationTest {

	private static final UUID HOBBIT = UUID.fromString("11111111-1111-1111-1111-111111111101");
	private static final UUID PRIDE = UUID.fromString("11111111-1111-1111-1111-111111111102");
	private static final UUID NINETEEN_EIGHTY_FOUR = UUID.fromString("11111111-1111-1111-1111-111111111103");
	private static final UUID MISSING = UUID.fromString("99999999-9999-9999-9999-999999999999");

	@Autowired
	private BorrowRecordService borrowRecordService;

	@Autowired
	private BookRepository bookRepository;

	@Test
	void borrowAvailableBookCreatesRecordAndMarksUnavailable() {
		var response = borrowRecordService.borrow("alice", HOBBIT);

		assertThat(response.bookId()).isEqualTo(HOBBIT);
		assertThat(response.userId()).isEqualTo("alice");
		assertThat(bookRepository.findById(HOBBIT)).get().extracting(book -> book.isAvailable()).isEqualTo(false);
	}

	@Test
	void borrowMissingBookThrowsNotFound() {
		assertThatThrownBy(() -> borrowRecordService.borrow("alice", MISSING))
				.isInstanceOf(NotFoundException.class);
	}

	@Test
	void borrowUnavailableBookThrowsConflict() {
		borrowRecordService.borrow("alice", PRIDE);

		assertThatThrownBy(() -> borrowRecordService.borrow("bob", PRIDE))
				.isInstanceOf(ConflictException.class)
				.hasMessageContaining("not available");
	}

	@Test
	void borrowSameBookTwiceForSameUserThrowsConflict() {
		borrowRecordService.borrow("alice", NINETEEN_EIGHTY_FOUR);

		assertThatThrownBy(() -> borrowRecordService.borrow("alice", NINETEEN_EIGHTY_FOUR))
				.isInstanceOf(ConflictException.class)
				.hasMessageContaining("already has an active borrow");
	}

	@Test
	void returnActiveBorrowMarksBookAvailable() {
		borrowRecordService.borrow("alice", HOBBIT);

		borrowRecordService.returnBook("alice", HOBBIT);

		assertThat(bookRepository.findById(HOBBIT)).get().extracting(book -> book.isAvailable()).isEqualTo(true);
		assertThat(borrowRecordService.listActiveBorrows("alice")).isEmpty();
	}

	@Test
	void returnWithoutActiveBorrowThrowsNotFound() {
		assertThatThrownBy(() -> borrowRecordService.returnBook("alice", HOBBIT))
				.isInstanceOf(NotFoundException.class);
	}

	@Test
	void listActiveBorrowsReturnsOnlyOpenLoansForUser() {
		borrowRecordService.borrow("alice", HOBBIT);
		borrowRecordService.borrow("alice", PRIDE);
		borrowRecordService.borrow("bob", NINETEEN_EIGHTY_FOUR);
		borrowRecordService.returnBook("alice", PRIDE);

		var aliceBorrows = borrowRecordService.listActiveBorrows("alice");

		assertThat(aliceBorrows).hasSize(1);
		assertThat(aliceBorrows.getFirst().bookId()).isEqualTo(HOBBIT);
	}
}
