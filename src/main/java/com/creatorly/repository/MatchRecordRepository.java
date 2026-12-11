package com.creatorly.repository;

import com.creatorly.entity.MatchRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface MatchRecordRepository extends JpaRepository<MatchRecord, Long> {
    Optional<MatchRecord> findByCreatorOneIdAndCreatorTwoId(Long creatorOneId, Long creatorTwoId);
}
