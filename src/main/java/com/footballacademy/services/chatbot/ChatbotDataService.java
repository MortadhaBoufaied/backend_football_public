package com.footballacademy.services.chatbot;

import com.footballacademy.model.ChatbotData;
import com.footballacademy.repository.ChatbotDataRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

@Service
@Transactional
public class ChatbotDataService {

    private final ChatbotDataRepository chatbotDataRepository;

    public ChatbotDataService(ChatbotDataRepository chatbotDataRepository) {
        this.chatbotDataRepository = chatbotDataRepository;
    }

    public ChatbotData uploadData(ChatbotData chatbotData) {
        validateChatbotData(chatbotData);
        chatbotData.setUploadedAt(LocalDateTime.now());
        return chatbotDataRepository.save(chatbotData);
    }

    public List<ChatbotData> getAllData() {
        List<ChatbotData> data = chatbotDataRepository.findAll();
        return data != null ? data : Collections.emptyList();
    }

    public ChatbotData getDataById(Long id) {
        return chatbotDataRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Chatbot data not found with id: " + id));
    }

    public void deleteData(Long id) {
        ChatbotData data = getDataById(id);
        chatbotDataRepository.delete(data);
    }

    public String analyzeData(Long chatbotDataId) {
        ChatbotData data = getDataById(chatbotDataId);
        return "Analysis completed for file: " + data.getFileName() +
                "\nFile type: " + data.getFileType() +
                "\nDescription: " + (data.getDescription() != null ? data.getDescription() : "No description") +
                "\nUploaded at: " + data.getUploadedAt();
    }

    public List<ChatbotData> getDataByFileType(String fileType) {
        List<ChatbotData> data = chatbotDataRepository.findByFileType(fileType);
        return data != null ? data : Collections.emptyList();
    }

    public List<ChatbotData> getRecentData(int days) {
        LocalDateTime since = LocalDateTime.now().minusDays(days);
        List<ChatbotData> data = chatbotDataRepository.findByUploadedAtAfter(since);
        return data != null ? data : Collections.emptyList();
    }

    private void validateChatbotData(ChatbotData chatbotData) {
        if (chatbotData.getFileName() == null || chatbotData.getFileName().trim().isEmpty())
            throw new RuntimeException("File name is required");
        if (chatbotData.getFileType() == null || chatbotData.getFileType().trim().isEmpty())
            throw new RuntimeException("File type is required");
        if (chatbotData.getFilePath() == null || chatbotData.getFilePath().trim().isEmpty())
            throw new RuntimeException("File path is required");
    }
}






