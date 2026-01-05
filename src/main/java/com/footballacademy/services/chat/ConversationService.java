package com.footballacademy.services.chat;

import com.footballacademy.model.Conversation;
import com.footballacademy.model.Message;
import com.footballacademy.repository.ConversationRepository;
import com.footballacademy.repository.MessageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@Service
public class ConversationService {

    @Autowired
    private ConversationRepository conversationRepository;

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private SimpMessageSendingOperations messagingTemplate;

    public List<Conversation> getUserConversations(Long userId) {
        List<Conversation> conversations = conversationRepository.findByParticipantId(userId);
        return conversations != null ? conversations : Collections.emptyList();
    }

    public Conversation createConversation(List<Long> participantIds, String title) {
        Conversation conversation = new Conversation(participantIds, title);
        Conversation savedConversation = conversationRepository.save(conversation);

        notifyConversationCreated(participantIds, savedConversation.getId());

        return savedConversation;
    }

    public Message sendMessage(Long conversationId, Long senderId, Long receiverId, String content) {
        Message message = new Message(conversationId, senderId, receiverId, content);
        Message savedMessage = messageRepository.save(message);

        messagingTemplate.convertAndSend("/topic/messages/" + conversationId, savedMessage);

        return savedMessage;
    }

    public List<Message> getConversationMessages(Long conversationId) {
        List<Message> messages = messageRepository.findByConversationIdOrderByTimestampAsc(conversationId);
        return messages != null ? messages : Collections.emptyList();
    }

    private void notifyConversationCreated(List<Long> participantIds, Long conversationId) {
        for (Long participantId : participantIds) {
            messagingTemplate.convertAndSend("/topic/conversations/" + participantId,
                    Map.of("conversationCreated", true, "conversationId", conversationId));
        }
    }
}






