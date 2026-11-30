package com.olympus.quiz.model;

public record AnswerResult(
        boolean correct,
        int selectedIndex,
        int correctIndex,
        String explanation,
        int damageTakenHalfHearts,
        int playerHalfHeartsAfter,
        EnemyDefinition enemyBefore,
        EnemyDefinition enemyAfter,
        boolean enemyDefeated,
        boolean levelCompleted,
        boolean gameVictory,
        boolean gameOver,
        int pointsEarned,
        int currentStreak
) {
    public double damageTakenHearts() {
        return damageTakenHalfHearts / 2.0;
    }

    public String damageTakenFormatted() {
        return String.format("-%.1f", damageTakenHearts());
    }

    public boolean timedOut() {
        return selectedIndex < 0;
    }
}
