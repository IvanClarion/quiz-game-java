package com.olympus.quiz.model;

import java.util.List;

public class Question {
    public static final int MAX_CHOICES = 4;

    private String id;
    private String topic;
    private String prompt;
    private String codeSnippet;
    private List<String> choices;
    private int correctIndex;
    private String explanation;

    public Question() {
    }

    public Question(String id,
                    String topic,
                    String prompt,
                    String codeSnippet,
                    List<String> choices,
                    int correctIndex,
                    String explanation) {
        this.id = id;
        this.topic = topic;
        this.prompt = prompt;
        this.codeSnippet = codeSnippet;
        this.choices = choices;
        this.correctIndex = correctIndex;
        this.explanation = explanation;
    }

    public String getId() {
        return id;
    }

    public String getTopic() {
        return topic;
    }

    public String getPrompt() {
        return prompt;
    }

    public String getCodeSnippet() {
        return codeSnippet;
    }

    public boolean hasCodeSnippet() {
        return codeSnippet != null && !codeSnippet.isBlank();
    }

    public List<String> getChoices() {
        return choices;
    }

    public int getCorrectIndex() {
        return correctIndex;
    }

    public String getCorrectChoiceText() {
        return choices.get(correctIndex);
    }

    public String getExplanation() {
        return explanation;
    }

    public boolean isCorrect(int selectedIndex) {
        return selectedIndex == correctIndex;
    }

    public void validate() {
        if (id == null || id.isBlank()) {
            throw new IllegalStateException("Question id must not be blank");
        }
        if (prompt == null || prompt.isBlank()) {
            throw new IllegalStateException("Question " + id + " prompt must not be blank");
        }
        if (choices == null || choices.size() < 2 || choices.size() > MAX_CHOICES) {
            throw new IllegalStateException("Question " + id + " must have between 2 and " + MAX_CHOICES + " choices");
        }
        if (correctIndex < 0 || correctIndex >= choices.size()) {
            throw new IllegalStateException("Question " + id + " has invalid correctIndex: " + correctIndex);
        }
        if (explanation == null || explanation.isBlank()) {
            throw new IllegalStateException("Question " + id + " explanation must not be blank");
        }
    }
}
