package com.creatorly.repository;

import com.creatorly.entity.CollaborationRequest;
import com.creatorly.entity.CollaborationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface CollaborationRequestRepository extends JpaRepository<CollaborationRequest, Long> {
    List<CollaborationRequest> findByReceiverIdOrderByCreatedAtDesc(Long receiverId);
    List<CollaborationRequest> findBySenderIdOrderByCreatedAtDesc(Long senderId);
    boolean existsBySenderIdAndReceiverIdAndStatus(Long senderId, Long receiverId, CollaborationStatus status);
    long countBySenderId(Long senderId);
    long countByReceiverId(Long receiverId);

    @Query("SELECT c FROM CollaborationRequest c WHERE (c.sender.id = :userId OR c.receiver.id = :userId) AND c.status = 'ACCEPTED' ORDER BY c.updatedAt DESC")
    List<CollaborationRequest> findAcceptedByUserId(@Param("userId") Long userId);

    @Query("SELECT COUNT(c) FROM CollaborationRequest c WHERE (c.sender.id = :userId OR c.receiver.id = :userId) AND c.status = 'ACCEPTED'")
    long countAcceptedByUserId(@Param("userId") Long userId);
}
