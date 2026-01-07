package com.footballacademy.chat.jms;

import com.footballacademy.DTO.chat.ChatMessageDTO;
import com.footballacademy.DTO.chat.ConversationSummaryDTO;
import com.footballacademy.DTO.chat.ParticipantDTO;
import com.footballacademy.model.Conversation;
import com.footballacademy.model.Message;
import com.footballacademy.model.User;
import com.footballacademy.repository.ConversationRepository;
import com.footballacademy.repository.MessageRepository;
import com.footballacademy.repository.UserRepository;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles chat message persistence + websocket fanout.
 *
 * This is used by:
 * - JMS consumer (normal async path)
 * - JMS producer fallback (when broker is unavailable)
 */
@Component
public class ChatMessageHandler {

    private final ConversationRepository conversationRepository;
    private final MessageRepository messageRepository;
    private final UserRepository userRepository;
    private final SimpMessageSendingOperations messaging;

    public ChatMessageHandler(ConversationRepository conversationRepository,
                              MessageRepository messageRepository,
                              UserRepository userRepository,
                              SimpMessageSendingOperations messaging) {
        this.conversationRepository = conversationRepository;
        this.messageRepository = messageRepository;
        this.userRepository = userRepository;
        this.messaging = messaging;
    }

    public void handle(ChatMessageEvent event) {
        Conversation conv = conversationRepository.findById(event.conversationId())
                .orElseThrow(() -> new RuntimeException("Conversation not found: " + event.conversationId()));

        Message msg = new Message(event.conversationId(), event.senderId(), event.receiverId(), event.content(), event.clientTempId());
        messageRepository.save(msg);

        conv.setUpdatedAt(LocalDateTime.now());
        conversationRepository.save(conv);

        ChatMessageDTO msgDto = new ChatMessageDTO(
                msg.getId(),
                msg.getConversationId(),
                msg.getSenderId(),
                msg.getReceiverId(),
                msg.getContent(),
                msg.getTimestamp(),
                msg.isRead(),
                msg.getClientTempId()
        );

        // fanout the message
        messaging.convertAndSend("/topic/messages/" + conv.getId(), msgDto);

        // fanout conversation summaries to each participant
        for (Long participantId : conv.getParticipantIds()) {
            long unread = 0;
            if (participantId != null) {
                unread = messageRepository.countByConversationIdAndReceiverIdAndReadFalse(conv.getId(), participantId);
            }

            List<ParticipantDTO> participants = new ArrayList<>();
            for (Long pid : conv.getParticipantIds()) {
                User u = userRepository.findById(pid).orElse(null);
                if (u != null) participants.add(new ParticipantDTO(u.getId(), u.getNom(), u.getEmail()));
                else participants.add(new ParticipantDTO(pid, "User #" + pid, null));
            }

            ConversationSummaryDTO summary = new ConversationSummaryDTO(
                    conv.getId(),
                    conv.getTitle(),
                    participants,
                    msg.getContent(),
                    msg.getTimestamp(),
                    unread,
                    conv.getUpdatedAt()
            );

            messaging.convertAndSend("/topic/conversations/" + participantId, summary);
        }
    }
}






