
package com.footballacademy.model;

import jakarta.persistence.*;

@Entity
@Table(name = "chatbot_data")
public class ChatbotData {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 2000)
    private String question;

    @Column(length = 10000)
    private String answer;

    @Column(length = 1000)
    private String tags;

    @Column(length = 2000)
    private String filePath; // e.g. "/chatbotFiles/<uuid>_original.ext"

    // getters & setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getQuestion() { return question; }
    public void setQuestion(String question) { this.question = question; }

    public String getAnswer() { return answer; }
    public void setAnswer(String answer) { this.answer = answer; }

    public String getTags() { return tags; }
    public void setTags(String tags) { this.tags = tags; }

    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }
}
