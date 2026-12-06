package com.elibrary.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "borrow_records")
public class BorrowRecord {

	@Id
	private UUID id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "book_id", nullable = false)
	private Book book;

	@Column(name = "user_id", nullable = false, length = 100)
	private String userId;

	@Column(name = "borrowed_at", nullable = false)
	private Instant borrowedAt;

	@Column(name = "returned_at")
	private Instant returnedAt;

	protected BorrowRecord() {
	}

	public BorrowRecord(UUID id, Book book, String userId, Instant borrowedAt) {
		this.id = id;
		this.book = book;
		this.userId = userId;
		this.borrowedAt = borrowedAt;
	}

	public UUID getId() {
		return id;
	}

	public Book getBook() {
		return book;
	}

	public String getUserId() {
		return userId;
	}

	public Instant getBorrowedAt() {
		return borrowedAt;
	}

	public Instant getReturnedAt() {
		return returnedAt;
	}

	public void markReturned(Instant returnedAt) {
		this.returnedAt = returnedAt;
	}

	public boolean isActive() {
		return returnedAt == null;
	}
}
