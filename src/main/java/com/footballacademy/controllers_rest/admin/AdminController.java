
package com.footballacademy.controllers_rest.admin;

import com.footballacademy.DTO.chatbot.ChatbotDataDTO;
import com.footballacademy.model.ChatbotData;
import com.footballacademy.services.admin.AdminService;
import com.footballacademy.services.auth.AuthService;
import com.footballacademy.services.chatbot.ChatbotDataService;
import com.footballacademy.util.MediaUrlUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
public class AdminController {

    private final AdminService adminService;
    private final AuthService authService;
    private final ChatbotDataService chatbotDataService;

    public AdminController(AdminService adminService, AuthService authService,
                           ChatbotDataService chatbotDataService) {
        this.adminService = adminService;
        this.authService = authService;
        this.chatbotDataService = chatbotDataService;
    }

    // ... existing user & academy endpoints unchanged ...

    /**
     * UPDATED: Accept multipart/form-data for chatbot data creation.
     */
    @PostMapping(value = "/chatbot-data", consumes = {"multipart/form-data"})
    public ResponseEntity<?> uploadChatbotData(
            @RequestParam("question") String question,
            @RequestParam("answer") String answer,
            @RequestParam(value = "tags", required = false) String tags,
            @RequestParam(value = "file", required = false) MultipartFile file,
            HttpServletRequest request
    ) {
        try {
            ChatbotData data = new ChatbotData();
            data.setQuestion(question);
            data.setAnswer(answer);
            data.setTags(tags);

            if (file != null && !file.isEmpty()) {
                String relPath = chatbotDataService.storeChatbotFile(file);
                data.setFilePath(relPath);
            }

            ChatbotData created = adminService.uploadChatbotData(data); // keep AdminService orchestration
            String abs = created.getFilePath() == null ? null : MediaUrlUtil.toAbsolute(request, created.getFilePath());
            ChatbotDataDTO dto = new ChatbotDataDTO(created.getId(), created.getQuestion(),
                    created.getAnswer(), created.getTags(), created.getFilePath(), abs);
            return ResponseEntity.status(HttpStatus.CREATED).body(dto);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to upload chatbot data: " + e.getMessage()));
        }
    }

    @GetMapping("/chatbot-data")
    public ResponseEntity<?> getAllChatbotData(HttpServletRequest request) {
        try {
            List<ChatbotData> data = adminService.getAllChatbotData();
            List<ChatbotDataDTO> dto = data.stream()
                    .map(d -> new ChatbotDataDTO(
                            d.getId(), d.getQuestion(), d.getAnswer(), d.getTags(),
                            d.getFilePath(),
                            d.getFilePath() == null ? null : MediaUrlUtil.toAbsolute(request, d.getFilePath())))
                    .collect(Collectors.toList());
            return ResponseEntity.ok(dto);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to fetch chatbot data: " + e.getMessage()));
        }
    }

    @DeleteMapping("/chatbot-data/{id}")
    public ResponseEntity<?> deleteChatbotData(@PathVariable Long id) {
        try {
            if (id == null || id <= 0) {
                return ResponseEntity.badRequest().body(Map.of("error", "Invalid chatbot data ID"));
            }
            // Delete through service (ensures file removal too)
            chatbotDataService.deleteData(id);
            return ResponseEntity.ok(Map.of("message", "Chatbot data deleted successfully"));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Chatbot data not found for deletion: " + e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to delete chatbot data: " + e.getMessage()));
        }
    }
}
