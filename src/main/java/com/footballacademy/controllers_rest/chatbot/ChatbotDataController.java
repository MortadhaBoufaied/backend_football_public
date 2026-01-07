
package com.footballacademy.controllers_rest.chatbot;

import com.footballacademy.DTO.chatbot.ChatbotDataDTO;
import com.footballacademy.model.ChatbotData;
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
@RequestMapping("/api/chatbot")
@CrossOrigin(origins = "*")
public class ChatbotDataController {

    private final ChatbotDataService chatbotDataService;

    public ChatbotDataController(ChatbotDataService chatbotDataService) {
        this.chatbotDataService = chatbotDataService;
    }

    @GetMapping
    public ResponseEntity<?> getAllData(HttpServletRequest request) {
        try {
            List<ChatbotData> data = chatbotDataService.getAllData();
            List<ChatbotDataDTO> dto = data.stream()
                    .map(d -> toDTO(d, request))
                    .collect(Collectors.toList());
            return ResponseEntity.ok(dto);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to fetch chatbot data: " + e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getDataById(@PathVariable Long id, HttpServletRequest request) {
        try {
            if (id == null || id <= 0) {
                return ResponseEntity.badRequest().body(Map.of("error", "Invalid data ID"));
            }
            ChatbotData data = chatbotDataService.getDataById(id);
            return ResponseEntity.ok(toDTO(data, request));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Chatbot data not found: " + e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to fetch chatbot data: " + e.getMessage()));
        }
    }

    @PostMapping(value = "/upload", consumes = {"multipart/form-data"})
    public ResponseEntity<?> uploadData(
            @RequestParam("question") String question,
            @RequestParam("answer") String answer,
            @RequestParam(value = "tags", required = false) String tags,
            @RequestParam(value = "file", required = false) MultipartFile file,
            HttpServletRequest request
    ) {
        try {
            if (question == null || question.isBlank())
                return ResponseEntity.badRequest().body(Map.of("error", "question is required"));
            if (answer == null || answer.isBlank())
                return ResponseEntity.badRequest().body(Map.of("error", "answer is required"));

            ChatbotData data = new ChatbotData();
            data.setQuestion(question);
            data.setAnswer(answer);
            data.setTags(tags);

            if (file != null && !file.isEmpty()) {
                String relPath = chatbotDataService.storeChatbotFile(file);
                data.setFilePath(relPath);
            }

            ChatbotData created = chatbotDataService.uploadData(data);
            return ResponseEntity.status(HttpStatus.CREATED).body(toDTO(created, request));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", "Failed to upload data: " + e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to upload data: " + e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteData(@PathVariable Long id) {
        try {
            if (id == null || id <= 0) {
                return ResponseEntity.badRequest().body(Map.of("error", "Invalid data ID"));
            }
            chatbotDataService.deleteData(id);
            return ResponseEntity.ok(Map.of("message", "Data deleted successfully"));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Chatbot data not found for deletion: " + e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to delete chatbot data: " + e.getMessage()));
        }
    }

    @PostMapping("/{id}/analyze")
    public ResponseEntity<?> analyzeData(@PathVariable Long id) {
        try {
            if (id == null || id <= 0) {
                return ResponseEntity.badRequest().body(Map.of("error", "Invalid data ID"));
            }
            String analysis = chatbotDataService.analyzeData(id);
            return ResponseEntity.ok(Map.of("analysis", analysis));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Chatbot data not found for analysis: " + e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to analyze data: " + e.getMessage()));
        }
    }

    private ChatbotDataDTO toDTO(ChatbotData d, HttpServletRequest request) {
        String rel = d.getFilePath();
        String abs = rel == null || rel.isBlank() ? null : com.footballacademy.util.MediaUrlUtil.toAbsolute(request, rel);
        return new ChatbotDataDTO(
                d.getId(),
                d.getQuestion(),
                d.getAnswer(),
                d.getTags(),
                rel,
                abs
        );
    }
}
