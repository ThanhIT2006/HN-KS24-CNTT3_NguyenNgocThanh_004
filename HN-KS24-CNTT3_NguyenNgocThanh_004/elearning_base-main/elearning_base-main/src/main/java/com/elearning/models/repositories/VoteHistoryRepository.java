package com.elearning.models.repositories;

import com.elearning.models.entities.VoteHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface VoteHistoryRepository extends JpaRepository<VoteHistory, Long> {
    Optional<VoteHistory> findByUserIdAndAnswerId(Long userId, Long answerId);
}
