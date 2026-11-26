package com.example.log_reg;

import java.util.List;

public class QuestionModel {
    private String question;
    private List<String> options;
    private String correctAnswer;
    private String description;

    // Constructor
    public QuestionModel(String question, List<String> options, String correctAnswer, String description) {
        this.question = question;
        this.options = options;
        this.correctAnswer = correctAnswer;
        this.description = description;
    }

    // Getters
    public String getQuestion() {
        return question;
    }

    public List<String> getOptions() {
        return options;
    }

    public String getCorrectAnswer() {
        return correctAnswer;
    }

    public String getDescription() {
        return description;
    }
}
