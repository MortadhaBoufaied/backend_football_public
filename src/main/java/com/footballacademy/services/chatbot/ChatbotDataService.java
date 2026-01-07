
package com.footballacademy.services.chatbot;

import com.footballacademy.model.ChatbotData;
import com.footballacademy.repository.ChatbotDataRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.List;
import java.util.UUID;

@Service
public class ChatbotDataService {

    private final ChatbotDataRepository repository;

    private final Path storageDir = Paths.get("src/main/resources/Files/chatbotFiles")
            .toAbsolutePath()
            .normalize();

    public ChatbotDataService(ChatbotDataRepository repository) {
        this.repository = repository;
        try {
            Files.createDirectories(storageDir);
        } catch (IOException e) {
            throw new RuntimeException("Failed to create chatbot files storage directory: " + storageDir, e);
        }
    }

    public String storeChatbotFile(MultipartFile file) {
        if (file == null || file.isEmpty()) return null;
        String originalName = file.getOriginalFilename() == null ? "file" : file.getOriginalFilename();
        String safeName = originalName.replaceAll("[\\r\\n]", "_").trim();
        String storedName = UUID.randomUUID() + "_" + safeName;

        Path target = storageDir.resolve(storedName);
        try {
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new RuntimeException("Failed to store chatbot file: " + safeName, e);
        }
        return "/chatbotFiles/" + storedName;
    }

    public ChatbotData uploadData(ChatbotData data) {
        if (data == null) throw new RuntimeException("Chatbot data cannot be null");
        return repository.save(data);
    }

    public void deleteData(Long id) {
        ChatbotData existing = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Chatbot data not found: " + id));

        if (existing.getFilePath() != null && !existing.getFilePath().isBlank()) {
            String rel = existing.getFilePath();
            if (rel.startsWith("/chatbotFiles/")) {
                Path filePath = storageDir.resolve(Path.of(rel.substring("/chatbotFiles/".length())));
                try { Files.deleteIfExists(filePath); } catch (IOException ignored) {}
            }
        }
        repository.deleteById(id);
    }

    public ChatbotData getDataById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Chatbot data not found: " + id));
    }

    public List<ChatbotData> getAllData() {
        return repository.findAll();
    }

    public String analyzeData(Long id) {
        ChatbotData data = getDataById(id);
        return "Analysis for ID " + id + ": question length=" +
                (data.getQuestion() == null ? 0 : data.getQuestion().length());
    }
}
