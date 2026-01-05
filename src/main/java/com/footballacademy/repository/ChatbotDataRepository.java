package com.footballacademy.repository;

import com.footballacademy.model.ChatbotData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ChatbotDataRepository extends JpaRepository<ChatbotData, Long> {

    List<ChatbotData> findByFileType(String fileType);

    List<ChatbotData> findByUploadedAtAfter(LocalDateTime dateTime);
}






