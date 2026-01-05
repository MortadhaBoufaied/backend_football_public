package com.footballacademy.repository;

import com.footballacademy.model.Conversation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ConversationRepository extends JpaRepository<Conversation, Long> {

    @Query("SELECT c FROM Conversation c WHERE :userId MEMBER OF c.participantIds ORDER BY c.updatedAt DESC")
    List<Conversation> findByParticipantIdOrderByUpdatedAtDesc(@Param("userId") Long userId);

    // Backward-compatible methods
    @Query("SELECT c FROM Conversation c WHERE :userId MEMBER OF c.participantIds")
    List<Conversation> findByParticipantId(@Param("userId") Long userId);


    @Query("select c from Conversation c where :a member of c.participantIds and :b member of c.participantIds and size(c.participantIds)=2")
    Optional<Conversation> findDirectBetween(@Param("a") Long a, @Param("b") Long b);
}






