package com.creatorly.repository;

import com.creatorly.entity.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface MessageRepository extends JpaRepository<Message, Long> {
    List<Message> findByCollaborationRequestIdOrderBySentAtAsc(Long collaborationRequestId);
    Optional<Message> findTopByCollaborationRequestIdOrderBySentAtDesc(Long collaborationRequestId);
    long countByReceiverIdAndIsReadFalse(Long receiverId);
    long countByCollaborationRequestIdAndReceiverIdAndIsReadFalse(Long collaborationRequestId, Long receiverId);
}
