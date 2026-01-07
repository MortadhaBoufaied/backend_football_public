package com.footballacademy.repository;

import com.footballacademy.model.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {

    List<Message> findByConversationIdOrderByTimestampAsc(Long conversationId);

    Optional<Message> findTopByConversationIdOrderByTimestampDesc(Long conversationId);

    long countByConversationIdAndReceiverIdAndReadFalse(Long conversationId, Long receiverId);

    List<Message> findByConversationIdAndReceiverIdAndReadFalse(Long conversationId, Long receiverId);
}






