
package com.footballacademy.controllers_mvc;

import com.footballacademy.model.ChatbotData;
import com.footballacademy.services.chatbot.ChatbotDataService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Controller
@RequestMapping("/admin")
public class AdminSettingsManageController {

    private final ChatbotDataService chatbotDataService;

    public AdminSettingsManageController(ChatbotDataService chatbotDataService) {
        this.chatbotDataService = chatbotDataService;
    }

    /**
     * Create a chatbot entry via admin MVC form (multipart/form-data).
     * Posts from templates/admin/settings/chatbot-data.html
     */
    @PostMapping("/chatbot-data")
    public String createChatbotData(@RequestParam String question,
                                    @RequestParam String answer,
                                    @RequestParam(required = false) String tags,
                                    @RequestParam(value = "file", required = false) MultipartFile file) {
        ChatbotData data = new ChatbotData();
        data.setQuestion(question);
        data.setAnswer(answer);
        data.setTags(tags);

        if (file != null && !file.isEmpty()) {
            String rel = chatbotDataService.storeChatbotFile(file);
            data.setFilePath(rel);
        }

        chatbotDataService.uploadData(data);
        return "redirect:/admin/view/chatbot-data";
    }

    /**
     * Delete an existing chatbot entry (and its file if present).
     */
    @PostMapping("/chatbot-data/{id}/delete")
    public String deleteChatbotData(@PathVariable Long id) {
        chatbotDataService.deleteData(id);
        return "redirect:/admin/view/chatbot-data";
    }

    /**
     * Analyze an entry (returns a simple text result).
     */
    @GetMapping("/chatbot-data/{id}/analyze")
    @ResponseBody
    public String analyzeChatbotData(@PathVariable Long id) {
        return chatbotDataService.analyzeData(id);
    }
}
