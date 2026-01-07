package com.footballacademy.controllers_rest.chat;

import com.footballacademy.DTO.chat.ContactDTO;
import com.footballacademy.model.User;
import com.footballacademy.repository.UserRepository;
import com.footballacademy.services.chat.ChatAccessService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chat")
@CrossOrigin(origins = "*")
public class ChatContactsController {

    private final UserRepository userRepository;
    private final ChatAccessService access;

    public ChatContactsController(UserRepository userRepository, ChatAccessService access) {
        this.userRepository = userRepository;
        this.access = access;
    }

    private User currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName() == null) throw new RuntimeException("Unauthorized");
        return userRepository.findByEmail(auth.getName()).orElseThrow();
    }

    @GetMapping("/contacts")
    public ResponseEntity<?> contacts(@RequestParam(value = "category", required = false) String category,
                                      @RequestParam(value = "q", required = false) String q) {
        try {
            User me = currentUser();
            List<ContactDTO> list = access.listContacts(me, category, q);
            return ResponseEntity.ok(list);
        } catch (Exception e) {
            return ResponseEntity.status(401).body(Map.of("error", e.getMessage()));
        }
    }
}






