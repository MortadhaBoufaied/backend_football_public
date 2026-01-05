package com.footballacademy.controllers_rest.chat;

import com.footballacademy.DTO.chat.*;
import com.footballacademy.chat.jms.ChatJmsProducer;
import com.footballacademy.chat.jms.ChatMessageEvent;
import com.footballacademy.model.Conversation;
import com.footballacademy.model.Message;
import com.footballacademy.model.User;
import com.footballacademy.repository.ConversationRepository;
import com.footballacademy.repository.MessageRepository;
import com.footballacademy.repository.UserRepository;
import com.footballacademy.services.chat.ChatAccessService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping({"/api/chat", "/api/conversations"})
@CrossOrigin(origins = "*")
public class ConversationController {

    private final ConversationRepository conversationRepository;
    private final MessageRepository messageRepository;
    private final UserRepository userRepository;
    private final ChatJmsProducer producer;
    private final ChatAccessService access;

    public ConversationController(ConversationRepository conversationRepository,
                                  MessageRepository messageRepository,
                                  UserRepository userRepository,
                                  ChatJmsProducer producer,
                                  ChatAccessService access) {
        this.conversationRepository = conversationRepository;
        this.messageRepository = messageRepository;
        this.userRepository = userRepository;
        this.producer = producer;
        this.access = access;
    }

    
    private ResponseEntity<Map<String, String>> error(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(Map.of("error", message));
    }

    private HttpStatus mapStatus(Exception e) {
        final String msg = (e.getMessage() == null) ? "" : e.getMessage().toLowerCase();
        if (msg.contains("unauthorized")) return HttpStatus.UNAUTHORIZED;
        if (msg.contains("forbidden")) return HttpStatus.FORBIDDEN;
        if (msg.contains("not found")) return HttpStatus.NOT_FOUND;
        return HttpStatus.INTERNAL_SERVER_ERROR;
    }

private User currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName() == null) throw new RuntimeException("Unauthorized");
        return userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    @GetMapping("/conversations")
    public ResponseEntity<?> list(@RequestParam(value = "userId", required = false) Long userId) {
        try {
            User me = currentUser();
            Long effectiveUserId = me.getId();
            if (userId != null && !Objects.equals(userId, me.getId())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Forbidden"));
            }

            List<Conversation> convs = conversationRepository.findByParticipantIdOrderByUpdatedAtDesc(effectiveUserId);
            List<ConversationSummaryDTO> out = new ArrayList<>();

            for (Conversation c : convs) {
                var lastOpt = messageRepository.findTopByConversationIdOrderByTimestampDesc(c.getId());
                String last = lastOpt.map(Message::getContent).orElse("");
                var lastAt = lastOpt.map(Message::getTimestamp).orElse(null);
                long unread = messageRepository.countByConversationIdAndReceiverIdAndReadFalse(c.getId(), effectiveUserId);

                List<ParticipantDTO> participants = new ArrayList<>();
                for (Long pid : c.getParticipantIds()) {
                    User u = userRepository.findById(pid).orElse(null);
                    if (u != null) participants.add(new ParticipantDTO(u.getId(), u.getNom(), u.getEmail()));
                    else participants.add(new ParticipantDTO(pid, "User #" + pid, null));
                }

                out.add(new ConversationSummaryDTO(
                        c.getId(),
                        c.getTitle(),
                        participants,
                        last,
                        lastAt,
                        unread,
                        c.getUpdatedAt()
                ));
            }

            return ResponseEntity.ok(out);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Failed to fetch conversations: " + e.getMessage()));
        }
    }

    /** Create/get a direct conversation with allowed user */
    @PostMapping("/conversations/direct")
    public ResponseEntity<?> direct(@RequestBody SendDirectConversationRequest req) {
        try {
            User me = currentUser();
            if (req == null || req.otherUserId() == null || req.otherUserId() <= 0) {
                return ResponseEntity.badRequest().body(Map.of("error", "Valid otherUserId is required"));
            }
            if (!access.canContact(me, req.otherUserId())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Not allowed"));
            }

            Conversation existing = conversationRepository.findDirectBetween(me.getId(), req.otherUserId()).orElse(null);
            if (existing != null) return ResponseEntity.ok(existing);

            Conversation c = new Conversation(List.of(me.getId(), req.otherUserId()), null);
            conversationRepository.save(c);
            return ResponseEntity.status(HttpStatus.CREATED).body(c);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to create conversation: " + e.getMessage()));
        }
    }

    @PostMapping("/conversations")
    public ResponseEntity<?> create(@RequestBody CreateConversationRequest req) {
        try {
            User me = currentUser();
            if (req == null || req.getParticipantIds() == null || req.getParticipantIds().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "participantIds is required"));
            }
            // must include requester
            if (!req.getParticipantIds().contains(me.getId())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Forbidden"));
            }
            // if direct chat with 2 participants, enforce access
            if (req.getParticipantIds().size() == 2) {
                Long other = req.getParticipantIds().stream().filter(id -> !id.equals(me.getId())).findFirst().orElse(null);
                if (other != null && !access.canContact(me, other)) {
                    return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Not allowed"));
                }
            }

            Conversation c = new Conversation(req.getParticipantIds(), req.getTitle());
            conversationRepository.save(c);
            return ResponseEntity.status(HttpStatus.CREATED).body(c);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to create conversation: " + e.getMessage()));
        }
    }

    @GetMapping("/conversations/{conversationId}/messages")
    public ResponseEntity<?> messages(@PathVariable Long conversationId,
                                      @RequestParam(value = "userId", required = false) Long userId) {
        try {
            User me = currentUser();
            if (userId != null && !Objects.equals(userId, me.getId())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Forbidden"));
            }

            Conversation conv = conversationRepository.findById(conversationId)
                    .orElseThrow(() -> new RuntimeException("Conversation not found"));
            if (!conv.getParticipantIds().contains(me.getId())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Forbidden"));
            }

            List<Message> list = messageRepository.findByConversationIdOrderByTimestampAsc(conversationId);
            List<ChatMessageDTO> out = new ArrayList<>();
            for (Message m : list) {
                out.add(new ChatMessageDTO(
                        m.getId(),
                        m.getConversationId(),
                        m.getSenderId(),
                        m.getReceiverId(),
                        m.getContent(),
                        m.getTimestamp(),
                        m.isRead(),
                        m.getClientTempId()
                ));
            }
            return ResponseEntity.ok(out);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to fetch messages: " + e.getMessage()));
        }
    }

    @PostMapping("/conversations/{conversationId}/messages")
    public ResponseEntity<?> send(@PathVariable Long conversationId,
                                  @RequestBody SendMessageRequest req) {
        try {
            User me = currentUser();
            if (req == null || req.content() == null || req.content().isBlank()) {
                return ResponseEntity.badRequest().body(Map.of("error", "content is required"));
            }

            Conversation conv = conversationRepository.findById(conversationId)
                    .orElseThrow(() -> new RuntimeException("Conversation not found"));
            if (!conv.getParticipantIds().contains(me.getId())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Forbidden"));
            }

            Long receiver = req.receiverId();
            if (receiver == null && conv.getParticipantIds().size() == 2) {
                receiver = conv.getParticipantIds().stream().filter(id -> !id.equals(me.getId())).findFirst().orElse(null);
            }
            if (receiver != null && !access.canContact(me, receiver)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Not allowed"));
            }

            String temp = (req.clientTempId() == null || req.clientTempId().isBlank())
                    ? UUID.randomUUID().toString() : req.clientTempId();

            producer.enqueue(new ChatMessageEvent(conversationId, me.getId(), receiver, req.content(), temp));
            return ResponseEntity.status(HttpStatus.ACCEPTED).body(new SendMessageAck(true, temp));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to queue message: " + e.getMessage()));
        }
    }

    @PutMapping("/conversations/{conversationId}/read")
    public ResponseEntity<?> markRead(@PathVariable Long conversationId,
                                      @RequestParam(value = "userId", required = false) Long userId) {
        try {
            User me = currentUser();
            if (userId != null && !Objects.equals(userId, me.getId())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Forbidden"));
            }

            List<Message> unread = messageRepository.findByConversationIdAndReceiverIdAndReadFalse(conversationId, me.getId());
            for (Message m : unread) {
                m.setRead(true);
            }
            messageRepository.saveAll(unread);

            return ResponseEntity.ok(Map.of("marked", unread.size()));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to mark as read: " + e.getMessage()));
        }
    }
}






