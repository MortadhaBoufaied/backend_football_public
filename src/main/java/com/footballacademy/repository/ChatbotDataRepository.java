
package com.footballacademy.repository;

import com.footballacademy.model.ChatbotData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ChatbotDataRepository extends JpaRepository<ChatbotData, Long> {
}
