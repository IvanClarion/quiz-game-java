package com.olympus.quiz;

import com.olympus.quiz.model.AnswerResult;
import com.olympus.quiz.model.DifficultyLevel;
import com.olympus.quiz.model.EnemyDefinition;
import com.olympus.quiz.model.GameState;
import com.olympus.quiz.model.Question;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GameStateTest {

    private static Question sampleQuestion() {
        return new Question("T-1", "Test", "2 + 2 = ?", "", List.of("3", "4", "5", "6"), 1, "2 + 2 = 4");
    }

    @Test
    void startsWithFiveHealthAtLevelOneStageOne() {
        GameState state = new GameState();
        assertEquals(DifficultyLevel.EASY, state.getCurrentLevel());
        assertEquals(1, state.getCurrentStage());
        assertEquals(5.0, state.getPlayerHealth(), 0.001);
        assertEquals(10, state.getPlayerHalfHearts());
        assertEquals(EnemyDefinition.TROJAN_WARRIOR, state.getCurrentEnemy());
    }

    @Test
    void verifiesAllEnemyStageMappingsAcrossAllThreeLevels() {
        // Level 1: Easy — Mortal Warriors
        for (int s = 1; s <= 3; s++) assertEquals(EnemyDefinition.TROJAN_WARRIOR, EnemyDefinition.forStage(DifficultyLevel.EASY, s));
        for (int s = 4; s <= 6; s++) assertEquals(EnemyDefinition.AGAMEMNON, EnemyDefinition.forStage(DifficultyLevel.EASY, s));
        for (int s = 7; s <= 10; s++) assertEquals(EnemyDefinition.ODYSSEUS, EnemyDefinition.forStage(DifficultyLevel.EASY, s));

        // Level 2: Medium — Hybrid Gods
        for (int s = 1; s <= 3; s++) assertEquals(EnemyDefinition.HERACLES, EnemyDefinition.forStage(DifficultyLevel.MEDIUM, s));
        for (int s = 4; s <= 6; s++) assertEquals(EnemyDefinition.ACHILLES, EnemyDefinition.forStage(DifficultyLevel.MEDIUM, s));
        for (int s = 7; s <= 10; s++) assertEquals(EnemyDefinition.PERSEUS, EnemyDefinition.forStage(DifficultyLevel.MEDIUM, s));

        // Level 3: Hard — The Full Gods
        for (int s = 1; s <= 3; s++) assertEquals(EnemyDefinition.NEMESIS, EnemyDefinition.forStage(DifficultyLevel.HARD, s));
        for (int s = 4; s <= 6; s++) assertEquals(EnemyDefinition.ATHENA, EnemyDefinition.forStage(DifficultyLevel.HARD, s));
        for (int s = 7; s <= 10; s++) assertEquals(EnemyDefinition.ZEUS, EnemyDefinition.forStage(DifficultyLevel.HARD, s));
    }

    @Test
    void levelOneDealsOnePointZeroDamagePerWrongAnswer() {
        GameState state = new GameState();
        Question q = sampleQuestion();

        double[] expectedAfter = {4.0, 3.0, 2.0, 1.0, 0.0};
        for (int i = 0; i < expectedAfter.length; i++) {
            AnswerResult res = state.submitAnswer(q, 0); // wrong
            assertFalse(res.correct());
            assertEquals(1.0, res.damageTakenHearts(), 0.001);
            assertEquals(expectedAfter[i], state.getPlayerHealth(), 0.001);
            assertEquals(1, state.getCurrentStage(), "Wrong answer stays on same stage until enemy is struck");
            assertEquals(i == expectedAfter.length - 1, res.gameOver());
        }
        assertTrue(state.isGameOver());
    }

    @Test
    void levelTwoDealsOnePointFiveDamagePerWrongAnswerWithHalfHeartPrecision() {
        GameState state = new GameState();
        state.startAtLevel(DifficultyLevel.MEDIUM);
        Question q = sampleQuestion();

        double[] expectedAfter = {3.5, 2.0, 0.5, 0.0};
        for (int i = 0; i < expectedAfter.length; i++) {
            AnswerResult res = state.submitAnswer(q, 0); // wrong
            assertEquals(1.5, res.damageTakenHearts(), 0.001);
            assertEquals(expectedAfter[i], state.getPlayerHealth(), 0.001);
            assertEquals(i == expectedAfter.length - 1, res.gameOver());
        }
        assertTrue(state.isGameOver());
    }

    @Test
    void levelThreeDealsTwoPointZeroDamagePerWrongAnswer() {
        GameState state = new GameState();
        state.startAtLevel(DifficultyLevel.HARD);
        Question q = sampleQuestion();

        double[] expectedAfter = {3.0, 1.0, 0.0};
        for (int i = 0; i < expectedAfter.length; i++) {
            AnswerResult res = state.submitAnswer(q, 0); // wrong
            assertEquals(2.0, res.damageTakenHearts(), 0.001);
            assertEquals(expectedAfter[i], state.getPlayerHealth(), 0.001);
            assertEquals(i == expectedAfter.length - 1, res.gameOver());
        }
        assertTrue(state.isGameOver());
    }

    @Test
    void completingLevelRestoresFullFiveHealthBeforeNextLevelAndDefeatingZeusWinsGame() {
        GameState state = new GameState();
        Question q = sampleQuestion();

        // Take 2 hits in Level 1 -> 3.0 HP remaining
        state.submitAnswer(q, 0);
        state.submitAnswer(q, 0);
        assertEquals(3.0, state.getPlayerHealth(), 0.001);

        // Clear all 10 stages of Level 1
        for (int stage = 1; stage <= 10; stage++) {
            AnswerResult r = state.submitAnswer(q, 1);
            assertTrue(r.correct());
            assertEquals(stage == 3 || stage == 6 || stage == 10, r.enemyDefeated());
            assertEquals(stage == 10, r.levelCompleted());
        }
        assertTrue(state.isAwaitingNextLevel());

        // Proceed to Level 2 -> Health MUST be restored to 5.0!
        DifficultyLevel next = state.proceedToNextLevel();
        assertEquals(DifficultyLevel.MEDIUM, next);
        assertEquals(1, state.getCurrentStage());
        assertEquals(5.0, state.getPlayerHealth(), 0.001);
        assertEquals(EnemyDefinition.HERACLES, state.getCurrentEnemy());

        // Take 2 hits in Level 2 (-3.0 HP -> 2.0 HP left) then clear all 10 stages
        state.submitAnswer(q, 0);
        state.submitAnswer(q, 0);
        assertEquals(2.0, state.getPlayerHealth(), 0.001);
        for (int stage = 1; stage <= 10; stage++) {
            state.submitAnswer(q, 1);
        }
        assertTrue(state.isAwaitingNextLevel());

        // Proceed to Level 3 -> Health restored to 5.0 again!
        assertEquals(DifficultyLevel.HARD, state.proceedToNextLevel());
        assertEquals(5.0, state.getPlayerHealth(), 0.001);
        assertEquals(EnemyDefinition.NEMESIS, state.getCurrentEnemy());

        // Clear all 10 stages of Level 3 -> Defeat Zeus -> Grand Victory!
        AnswerResult finalBlow = null;
        for (int stage = 1; stage <= 10; stage++) {
            finalBlow = state.submitAnswer(q, 1);
        }
        assertNotNull(finalBlow);
        assertTrue(finalBlow.gameVictory());
        assertEquals(EnemyDefinition.ZEUS, finalBlow.enemyBefore());
        assertTrue(state.isVictory());
    }

    @Test
    void retryCurrentLevelRestoresFullHealthAtStageOne() {
        GameState state = new GameState();
        state.startAtLevel(DifficultyLevel.MEDIUM);
        Question q = sampleQuestion();

        state.submitAnswer(q, 1); // advance to stage 2
        // Lose all HP
        for (int i = 0; i < 4; i++) {
            state.submitAnswer(q, 0);
        }
        assertTrue(state.isGameOver());

        state.retryCurrentLevel();
        assertFalse(state.isGameOver());
        assertEquals(DifficultyLevel.MEDIUM, state.getCurrentLevel());
        assertEquals(1, state.getCurrentStage());
        assertEquals(5.0, state.getPlayerHealth(), 0.001);
    }

    @Test
    void verifiesPerLevelQuestionTimeLimits() {
        assertEquals(30, DifficultyLevel.EASY.getQuestionTimeSeconds());
        assertEquals(60, DifficultyLevel.MEDIUM.getQuestionTimeSeconds());
        assertEquals(120, DifficultyLevel.HARD.getQuestionTimeSeconds());
    }

    @Test
    void timeoutDealsLevelDamageResetsStreakAndTriggersGameOverAtZeroHealth() {
        GameState state = new GameState();
        state.startAtLevel(DifficultyLevel.HARD);
        Question q = sampleQuestion();

        state.submitAnswer(q, 1); // streak = 1, stage = 2
        assertEquals(1, state.getStreak());

        AnswerResult t1 = state.submitTimeout(q);
        assertFalse(t1.correct());
        assertTrue(t1.timedOut());
        assertEquals(2.0, t1.damageTakenHearts(), 0.001);
        assertEquals(3.0, state.getPlayerHealth(), 0.001);
        assertEquals(0, state.getStreak());
        assertEquals(2, state.getCurrentStage());

        state.submitTimeout(q); // 1.0 HP
        AnswerResult t3 = state.submitTimeout(q); // 0.0 HP -> Game Over
        assertTrue(t3.timedOut());
        assertTrue(t3.gameOver());
        assertTrue(state.isGameOver());
    }
}
