package com.olympus.quiz.model;

import java.util.Optional;

public enum DifficultyLevel {
    EASY(
            1,
            "Mortal Warriors",
            "ACT I — SIEGE OF TROY",
            "Basic Java",
            2,
            30,
            "/questions/level1_basic.json",
            "#E5A93C"
    ),
    MEDIUM(
            2,
            "Hybrid Gods",
            "ACT II — TRIAL OF DEMIGODS",
            "Intermediate Java",
            3,
            60,
            "/questions/level2_intermediate.json",
            "#4AC9B0"
    ),
    HARD(
            3,
            "The Full Gods",
            "ACT III — WRATH OF OLYMPUS",
            "Java Output Tracing",
            4,
            120,
            "/questions/level3_tracing.json",
            "#B978F5"
    );

    private final int levelNumber;
    private final String tierTitle;
    private final String actTitle;
    private final String topicLabel;
    private final int damageHalfHearts;
    private final int questionTimeSeconds;
    private final String questionResource;
    private final String accentHex;

    DifficultyLevel(int levelNumber,
                    String tierTitle,
                    String actTitle,
                    String topicLabel,
                    int damageHalfHearts,
                    int questionTimeSeconds,
                    String questionResource,
                    String accentHex) {
        this.levelNumber = levelNumber;
        this.tierTitle = tierTitle;
        this.actTitle = actTitle;
        this.topicLabel = topicLabel;
        this.damageHalfHearts = damageHalfHearts;
        this.questionTimeSeconds = questionTimeSeconds;
        this.questionResource = questionResource;
        this.accentHex = accentHex;
    }

    public int getLevelNumber() {
        return levelNumber;
    }

    public String getTierTitle() {
        return tierTitle;
    }

    public String getActTitle() {
        return actTitle;
    }

    public String getTopicLabel() {
        return topicLabel;
    }

    /** Damage in half-hearts: 2 = 1.0 HP, 3 = 1.5 HP, 4 = 2.0 HP. */
    public int getDamageHalfHearts() {
        return damageHalfHearts;
    }

    public double getDamageHearts() {
        return damageHalfHearts / 2.0;
    }

    public String getDamageFormatted() {
        return String.format("-%.1f", getDamageHearts());
    }

    /** Per-question countdown duration in seconds (L1: 30s, L2: 60s, L3: 120s). */
    public int getQuestionTimeSeconds() {
        return questionTimeSeconds;
    }

    public String getTimeLimitLabel() {
        if (questionTimeSeconds >= 120 && questionTimeSeconds % 60 == 0) {
            return (questionTimeSeconds / 60) + " min";
        }
        return questionTimeSeconds + "s";
    }

    public String getDifficultyName() {
        return switch (this) {
            case EASY -> "EASY";
            case MEDIUM -> "MEDIUM";
            case HARD -> "HARD";
        };
    }

    public String getQuestionResource() {
        return questionResource;
    }

    public String getAccentHex() {
        return accentHex;
    }

    public Optional<DifficultyLevel> next() {
        return switch (this) {
            case EASY -> Optional.of(MEDIUM);
            case MEDIUM -> Optional.of(HARD);
            case HARD -> Optional.empty();
        };
    }

    public static DifficultyLevel fromLevelNumber(int number) {
        for (DifficultyLevel level : values()) {
            if (level.levelNumber == number) {
                return level;
            }
        }
        throw new IllegalArgumentException("Unknown level number: " + number);
    }
}
