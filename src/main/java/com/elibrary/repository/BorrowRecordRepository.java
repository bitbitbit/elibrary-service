package com.elibrary.repository;

import com.elibrary.model.BorrowRecord;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BorrowRecordRepository extends JpaRepository<BorrowRecord, UUID> {

	@Query("""
			select br from BorrowRecord br
			join fetch br.book
			where br.userId = :userId and br.returnedAt is null
			""")
	List<BorrowRecord> findActiveByUserId(@Param("userId") String userId);

	Optional<BorrowRecord> findByUserIdAndBook_IdAndReturnedAtIsNull(String userId, UUID bookId);
}
