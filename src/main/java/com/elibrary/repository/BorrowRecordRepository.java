package com.elibrary.repository;

import com.elibrary.model.BorrowRecord;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BorrowRecordRepository extends JpaRepository<BorrowRecord, UUID> {

	List<BorrowRecord> findByUserIdAndReturnedAtIsNull(String userId);

	Optional<BorrowRecord> findByUserIdAndBook_IdAndReturnedAtIsNull(String userId, UUID bookId);
}
