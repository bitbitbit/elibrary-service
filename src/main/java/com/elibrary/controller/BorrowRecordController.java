package com.elibrary.controller;

import com.elibrary.dto.ActiveBorrowResponse;
import com.elibrary.dto.BorrowRequest;
import com.elibrary.dto.BorrowResponse;
import com.elibrary.service.BorrowRecordService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users/{userId}/borrows")
public class BorrowRecordController {

	private final BorrowRecordService borrowRecordService;

	public BorrowRecordController(BorrowRecordService borrowRecordService) {
		this.borrowRecordService = borrowRecordService;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public BorrowResponse borrow(
			@PathVariable String userId, @Valid @RequestBody BorrowRequest request) {
		return borrowRecordService.borrow(userId, request.bookId());
	}

	@GetMapping
	public List<ActiveBorrowResponse> listBorrows(@PathVariable String userId) {
		return borrowRecordService.listActiveBorrows(userId);
	}

	@DeleteMapping("/{bookId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void returnBook(@PathVariable String userId, @PathVariable UUID bookId) {
		borrowRecordService.returnBook(userId, bookId);
	}
}
