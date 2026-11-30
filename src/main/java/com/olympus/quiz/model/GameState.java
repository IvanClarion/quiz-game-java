package com.olympus.quiz.model;

import java.util.Optional;

public final class GameState {
    /** 10 half-hearts = 5.0 total health, enabling exact -1.0, -1.5, and -2.0 damage math. */
    public static final int MAX_HALF_HEARTS = 10;
    public static final int STAGES_PER_LEVEL = 10;

    private DifficultyLevel currentLevel;
    private int currentStage;
    private int playerHalfHearts;
    private String playerName = "JAVA HOPLITE";
    private boolean practiceMode = false;
    private int highestLevelReached = 1;

    private int score;
    private int streak;
    private int bestStreak;
    private int totalAnswered;
    private int totalCorrect;

    private int levelAnswered;
    private int levelCorrect;
    private int levelDamageTakenHalfHearts;

    private boolean awaitingNextLevel;
    private boolean gameOver;
    private boolean victory;

    public GameState() {
        resetFullRun();
    }

    public void resetFullRun() {
        startFullPlay("JAVA HOPLITE");
    }

    public void startFullPlay(String name) {
        this.practiceMode = false;
        String trimmed = name == null ? "" : name.trim();
        this.playerName = trimmed.isEmpty() ? "JAVA HOPLITE" : trimmed;
        this.highestLevelReached = 1;
        startAtLevel(DifficultyLevel.EASY);
        this.score = 0;
        this.streak = 0;
        this.bestStreak = 0;
        this.totalAnswered = 0;
        this.totalCorrect = 0;
    }

    public void startPracticeLevel(DifficultyLevel level) {
        this.practiceMode = true;
        this.playerName = "PRACTICE";
        this.highestLevelReached = level.getLevelNumber();
        startAtLevel(level);
        this.score = 0;
        this.streak = 0;
        this.bestStreak = 0;
        this.totalAnswered = 0;
        this.totalCorrect = 0;
    }

    public void startAtLevel(DifficultyLevel level) {
        this.currentLevel = level;
        this.currentStage = 1;
        this.highestLevelReached = Math.max(this.highestLevelReached, level.getLevelNumber());
        this.playerHalfHearts = MAX_HALF_HEARTS;
        this.levelAnswered = 0;
        this.levelCorrect = 0;
        this.levelDamageTakenHalfHearts = 0;
        this.awaitingNextLevel = false;
        this.gameOver = false;
        this.victory = false;
    }

    public void retryCurrentLevel() {
        DifficultyLevel levelToRetry = this.currentLevel;
        this.streak = 0;
        startAtLevel(levelToRetry);
    }

    public void restoreFullHealth() {
        this.playerHalfHearts = MAX_HALF_HEARTS;
    }

    public AnswerResult submitAnswer(Question question, int selectedChoiceIndex) {
        if (gameOver || victory || awaitingNextLevel) {
            throw new IllegalStateException("Cannot submit an answer in the current state.");
        }
        if (selectedChoiceIndex < 0 || selectedChoiceIndex >= question.getChoices().size()) {
            throw new IllegalArgumentException("Choice index out of bounds: " + selectedChoiceIndex);
        }

        EnemyDefinition enemyBefore = getCurrentEnemy();
        totalAnswered++;
        levelAnswered++;

        boolean correct = question.isCorrect(selectedChoiceIndex);
        if (correct) {
            totalCorrect++;
            levelCorrect++;
            streak++;
            bestStreak = Math.max(bestStreak, streak);

            int points = (100 * currentLevel.getLevelNumber()) + (streak * 25);
            score += points;

            boolean enemyDefeated = currentStage == enemyBefore.getEndStage();
            boolean levelCompleted = false;
            boolean gameVictory = false;
            EnemyDefinition enemyAfter = enemyBefore;

            if (currentStage == STAGES_PER_LEVEL) {
                if (currentLevel.next().isEmpty()) {
                    victory = true;
                    gameVictory = true;
                } else {
                    awaitingNextLevel = true;
                    levelCompleted = true;
                }
            } else {
                currentStage++;
                enemyAfter = getCurrentEnemy();
            }

            return new AnswerResult(
                    true,
                    selectedChoiceIndex,
                    question.getCorrectIndex(),
                    question.getExplanation(),
                    0,
                    playerHalfHearts,
                    enemyBefore,
                    enemyAfter,
                    enemyDefeated,
                    levelCompleted,
                    gameVictory,
                    false,
                    points,
                    streak
            );
        } else {
            return applyMissPenalty(question, selectedChoiceIndex, enemyBefore);
        }
    }

    /** Applies the current level's enemy strike penalty when a question timer expires. */
    public AnswerResult submitTimeout(Question question) {
        if (gameOver || victory || awaitingNextLevel) {
            throw new IllegalStateException("Cannot apply timeout in the current state.");
        }
        EnemyDefinition enemyBefore = getCurrentEnemy();
        totalAnswered++;
        levelAnswered++;
        return applyMissPenalty(question, -1, enemyBefore);
    }

    private AnswerResult applyMissPenalty(Question question, int selectedChoiceIndex, EnemyDefinition enemyBefore) {
        streak = 0;
        int dmg = currentLevel.getDamageHalfHearts();
        playerHalfHearts = Math.max(0, playerHalfHearts - dmg);
        levelDamageTakenHalfHearts += dmg;

        if (playerHalfHearts == 0) {
            gameOver = true;
        }

        return new AnswerResult(
                false,
                selectedChoiceIndex,
                question.getCorrectIndex(),
                question.getExplanation(),
                dmg,
                playerHalfHearts,
                enemyBefore,
                enemyBefore,
                false,
                false,
                false,
                gameOver,
                0,
                0
        );
    }

    /** Restores player health back to full 5.0 HP and advances to Stage 1 of the next level. */
    public DifficultyLevel proceedToNextLevel() {
        if (!awaitingNextLevel) {
            throw new IllegalStateException("Not awaiting level transition.");
        }
        Optional<DifficultyLevel> next = currentLevel.next();
        if (next.isEmpty()) {
            throw new IllegalStateException("No further levels after " + currentLevel);
        }
        this.currentLevel = next.get();
        this.currentStage = 1;
        this.highestLevelReached = Math.max(this.highestLevelReached, this.currentLevel.getLevelNumber());
        this.levelAnswered = 0;
        this.levelCorrect = 0;
        this.levelDamageTakenHalfHearts = 0;
        this.awaitingNextLevel = false;
        restoreFullHealth();
        return this.currentLevel;
    }

    public String getPlayerName() {
        return playerName;
    }

    public boolean isPracticeMode() {
        return practiceMode;
    }

    public int getHighestLevelReached() {
        return highestLevelReached;
    }

    public DifficultyLevel getCurrentLevel() {
        return currentLevel;
    }

    public int getCurrentStage() {
        return currentStage;
    }

    public EnemyDefinition getCurrentEnemy() {
        return EnemyDefinition.forStage(currentLevel, currentStage);
    }

    public int getPlayerHalfHearts() {
        return playerHalfHearts;
    }

    public double getPlayerHealth() {
        return playerHalfHearts / 2.0;
    }

    public double getMaxHealth() {
        return MAX_HALF_HEARTS / 2.0;
    }

    public String getPlayerHealthFormatted() {
        return String.format("%.1f / %.1f", getPlayerHealth(), getMaxHealth());
    }

    public int getScore() {
        return score;
    }

    public int getStreak() {
        return streak;
    }

    public int getBestStreak() {
        return bestStreak;
    }

    public int getTotalAnswered() {
        return totalAnswered;
    }

    public int getTotalCorrect() {
        return totalCorrect;
    }

    public int getLevelAnswered() {
        return levelAnswered;
    }

    public int getLevelCorrect() {
        return levelCorrect;
    }

    public double getLevelDamageTakenHearts() {
        return levelDamageTakenHalfHearts / 2.0;
    }

    public double getOverallAccuracyPercent() {
        return totalAnswered == 0 ? 100.0 : (totalCorrect * 100.0) / totalAnswered;
    }

    public double getLevelAccuracyPercent() {
        return levelAnswered == 0 ? 100.0 : (levelCorrect * 100.0) / levelAnswered;
    }

    public boolean isAwaitingNextLevel() {
        return awaitingNextLevel;
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public boolean isVictory() {
        return victory;
    }

    public String computeOlympusRank() {
        double acc = getOverallAccuracyPercent();
        if (victory && acc >= 92.0) return "S — CHAMPION OF OLYMPUS";
        if (victory && acc >= 80.0) return "A — HERO OF THE AEGEAN";
        if (victory) return "B — VICTOR OF THE TRIALS";
        return "C — FALLEN WARRIOR";
    }
}
