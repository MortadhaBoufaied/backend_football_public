
package com.footballacademy.DTO.chatbot;

/**
 * DTO for returning chatbot entries with absolute file URL resolved server-side.
 */
public record ChatbotDataDTO(
        Long id,
        String question,
        String answer,
        String tags,
        String filePath,    // relative (persisted)
        String fileUrl      // absolute URL (for frontend usage)
) {}
