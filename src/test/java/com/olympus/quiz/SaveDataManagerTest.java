package com.olympus.quiz;

import com.olympus.quiz.data.SaveDataManager;
import com.olympus.quiz.model.DifficultyLevel;
import com.olympus.quiz.model.GameState;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SaveDataManagerTest {

    @TempDir
    Path tempDir;

    @Test
    void recordsFullPlayLeaderboardSortedByScoreThenHighestLevelAndPersistsToDisk() {
        Path savePath = tempDir.resolve("save.json");
        SaveDataManager manager = new SaveDataManager(savePath);

        int r1 = manager.recordFullPlayRun("AthenaFan", 1800, 2, 6, false);
        int r2 = manager.recordFullPlayRun("Yoshi", 4500, 3, 14, true);
        int r3 = manager.recordFullPlayRun("Odysseus", 1800, 3, 5, false);

        assertEquals(1, r1);
        assertEquals(1, r2);
        assertEquals(2, r3); // Same score 1800 as AthenaFan, but higher level (3 > 2)!

        // Reload from disk to confirm JSON persistence
        SaveDataManager reloaded = new SaveDataManager(savePath);
        List<SaveDataManager.LeaderboardEntry> board = reloaded.getLeaderboard();
        assertEquals(3, board.size());

        assertEquals("Yoshi", board.get(0).name);
        assertEquals(4500, board.get(0).score);
        assertEquals(3, board.get(0).highestLevel);
        assertTrue(board.get(0).clearedAll);

        assertEquals("Odysseus", board.get(1).name);
        assertEquals(1800, board.get(1).score);
        assertEquals(3, board.get(1).highestLevel);

        assertEquals("AthenaFan", board.get(2).name);
        assertEquals(1800, board.get(2).score);
        assertEquals(2, board.get(2).highestLevel);
    }

    @Test
    void distinguishesFullPlayFromPracticeModeInGameState() {
        GameState state = new GameState();

        state.startFullPlay("Leonidas");
        assertFalse(state.isPracticeMode());
        assertEquals("Leonidas", state.getPlayerName());
        assertEquals(DifficultyLevel.EASY, state.getCurrentLevel());
        assertEquals(1, state.getHighestLevelReached());

        state.startPracticeLevel(DifficultyLevel.HARD);
        assertTrue(state.isPracticeMode());
        assertEquals(DifficultyLevel.HARD, state.getCurrentLevel());
    }

    @Test
    void sanitizesAndCapsWarriorNameLength() {
        assertEquals("Alex the Great", SaveDataManager.sanitizeName("   Alex   the   Great   "));
        assertEquals(SaveDataManager.MAX_NAME_LENGTH,
                SaveDataManager.sanitizeName("ABCDEFGHIJKLMNOPQRSTUVWXYZ12345").length());
        assertEquals("", SaveDataManager.sanitizeName("    "));
    }
}
