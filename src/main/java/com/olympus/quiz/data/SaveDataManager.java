package com.olympus.quiz.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public final class SaveDataManager {
    public static final int MAX_LEADERBOARD_ENTRIES = 25;
    public static final int MAX_NAME_LENGTH = 20;

    public static final class LeaderboardEntry {
        public String name;
        public int score;
        public int highestLevel;
        public boolean clearedAll;
        public long timestamp;

        public LeaderboardEntry() {
        }

        public LeaderboardEntry(String name, int score, int highestLevel, boolean clearedAll, long timestamp) {
            this.name = name;
            this.score = score;
            this.highestLevel = highestLevel;
            this.clearedAll = clearedAll;
            this.timestamp = timestamp;
        }

        public String highestLevelDisplay() {
            String base = switch (highestLevel) {
                case 1 -> "Level 1 (Easy)";
                case 2 -> "Level 2 (Medium)";
                case 3 -> "Level 3 (Hard)";
                default -> "Level " + highestLevel;
            };
            return clearedAll ? base + " ★" : base;
        }
    }

    public static final class SaveData {
        public int highScore;
        public int highestLevelReached = 1;
        public int victories;
        public int bestStreak;
        public String lastPlayerName = "";
        public List<LeaderboardEntry> leaderboard = new ArrayList<>();
    }

    private static final Comparator<LeaderboardEntry> RANK_ORDER = Comparator
            .comparingInt((LeaderboardEntry e) -> e.score).reversed()
            .thenComparing(Comparator.comparingInt((LeaderboardEntry e) -> e.highestLevel).reversed())
            .thenComparing(Comparator.comparing((LeaderboardEntry e) -> e.clearedAll).reversed())
            .thenComparingLong(e -> e.timestamp);

    private final Path saveFile;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private SaveData data;

    public SaveDataManager() {
        this(Path.of(System.getProperty("user.home"), ".olympus-quiz", "save.json"));
    }

    public SaveDataManager(Path saveFile) {
        this.saveFile = saveFile;
        this.data = load();
    }

    private SaveData load() {
        try {
            if (Files.exists(saveFile)) {
                String json = Files.readString(saveFile, StandardCharsets.UTF_8);
                SaveData parsed = gson.fromJson(json, SaveData.class);
                if (parsed != null) {
                    if (parsed.leaderboard == null) {
                        parsed.leaderboard = new ArrayList<>();
                    }
                    if (parsed.lastPlayerName == null) {
                        parsed.lastPlayerName = "";
                    }
                    parsed.leaderboard.sort(RANK_ORDER);
                    return parsed;
                }
            }
        } catch (Exception ignored) {
            // Fall back to fresh save data
        }
        return new SaveData();
    }

    public static String sanitizeName(String rawName) {
        if (rawName == null) return "";
        String trimmed = rawName.trim().replaceAll("\\s+", " ");
        if (trimmed.length() > MAX_NAME_LENGTH) {
            trimmed = trimmed.substring(0, MAX_NAME_LENGTH).trim();
        }
        return trimmed;
    }

    /**
     * Records a completed Full Play run to the persistent leaderboard and aggregate stats.
     * Practice / Trial runs must NOT call this method.
     *
     * @return 1-based leaderboard rank (1..MAX_LEADERBOARD_ENTRIES), or -1 if outside top entries.
     */
    public int recordFullPlayRun(String rawName, int score, int highestLevel, int bestStreak, boolean victory) {
        String cleanName = sanitizeName(rawName);
        if (cleanName.isEmpty()) {
            cleanName = "Hoplites";
        }
        data.lastPlayerName = cleanName;

        if (score > data.highScore) {
            data.highScore = score;
        }
        if (highestLevel > data.highestLevelReached) {
            data.highestLevelReached = highestLevel;
        }
        if (bestStreak > data.bestStreak) {
            data.bestStreak = bestStreak;
        }
        if (victory) {
            data.victories++;
        }

        LeaderboardEntry entry = new LeaderboardEntry(
                cleanName,
                Math.max(0, score),
                Math.max(1, Math.min(3, highestLevel)),
                victory,
                System.currentTimeMillis()
        );
        data.leaderboard.add(entry);
        data.leaderboard.sort(RANK_ORDER);
        if (data.leaderboard.size() > MAX_LEADERBOARD_ENTRIES) {
            data.leaderboard = new ArrayList<>(data.leaderboard.subList(0, MAX_LEADERBOARD_ENTRIES));
        }

        persist();
        int idx = data.leaderboard.indexOf(entry);
        return idx >= 0 ? (idx + 1) : -1;
    }

    public List<LeaderboardEntry> getLeaderboard() {
        return Collections.unmodifiableList(data.leaderboard);
    }

    public String getLastPlayerName() {
        return data.lastPlayerName == null ? "" : data.lastPlayerName;
    }

    private void persist() {
        try {
            Files.createDirectories(saveFile.getParent());
            Files.writeString(saveFile, gson.toJson(data), StandardCharsets.UTF_8);
        } catch (Exception ignored) {
            // Non-fatal if disk is read-only
        }
    }

    public SaveData getData() {
        return data;
    }
}
