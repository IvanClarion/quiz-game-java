package com.olympus.quiz.model;

import java.util.Arrays;
import java.util.List;

public enum EnemyDefinition {
    // Level 1: Easy — Mortal Warriors (-1.0 HP per hit)
    TROJAN_WARRIOR(
            DifficultyLevel.EASY, 1, 3,
            "Trojan Warrior", "Spearman of Ilium", "WARRIOR",
            "Bronze Spear Thrust", AttackVfx.SPEAR_LUNGE, BackdropTheme.GATES_OF_TROY,
            "A bronze-clad sentinel defending the ancient gates of Troy.",
            "#D97736"
    ),
    AGAMEMNON(
            DifficultyLevel.EASY, 4, 6,
            "Agamemnon", "King of Mycenae", "PRE-BOSS",
            "Royal Bronze Cleave", AttackVfx.HEAVY_CLEAVE, BackdropTheme.MYCENAEAN_CAMP,
            "Warlord of Mycenae wearing the gleaming golden death mask.",
            "#E05252"
    ),
    ODYSSEUS(
            DifficultyLevel.EASY, 7, 10,
            "Odysseus", "Cunning King of Ithaca", "LEVEL BOSS",
            "Volley of Eurytus", AttackVfx.ARROW_VOLLEY, BackdropTheme.WOODEN_HORSE,
            "Master tactician of the Trojan Horse, armed with the Great Bow.",
            "#4A9AE8"
    ),

    // Level 2: Medium — Hybrid Gods (-1.5 HP per hit)
    HERACLES(
            DifficultyLevel.MEDIUM, 1, 3,
            "Heracles", "Champion of Twelve Labors", "HYBRID GOD",
            "Nemean Club Slam", AttackVfx.CLUB_SHOCKWAVE, BackdropTheme.NEMEAN_RUINS,
            "Demigod draped in the impervious hide of the Nemean Lion.",
            "#C99142"
    ),
    ACHILLES(
            DifficultyLevel.MEDIUM, 4, 6,
            "Achilles", "Swift-Footed Myrmidon", "PRE-BOSS",
            "Hephaestus Twin Thrust", AttackVfx.GOLDEN_THRUST, BackdropTheme.SCAMANDER_PLAINS,
            "Blazing golden demigod tempered in the River Styx.",
            "#F0C43E"
    ),
    PERSEUS(
            DifficultyLevel.MEDIUM, 7, 10,
            "Perseus", "Slayer of Medusa", "LEVEL BOSS",
            "Gorgon Aegis Gaze", AttackVfx.GORGON_BEAM, BackdropTheme.GORGON_CAVERN,
            "Hero of winged sandals bearing the Harpe blade and Medusa's mirrored shield.",
            "#42C79A"
    ),

    // Level 3: Hard — The Full Gods (-2.0 HP per hit)
    NEMESIS(
            DifficultyLevel.HARD, 1, 3,
            "Nemesis", "Goddess of Retribution", "FULL GOD",
            "Scales of Hubris", AttackVfx.RETRIBUTION_SLASH, BackdropTheme.BRIDGE_OF_FATE,
            "Winged arbiter of fate who punishes every flawed output trace.",
            "#A864F5"
    ),
    ATHENA(
            DifficultyLevel.HARD, 4, 6,
            "Athena", "Goddess of Wisdom & War", "PRE-BOSS",
            "Aegis Radiant Lance", AttackVfx.WISDOM_LANCE, BackdropTheme.CLOUD_PARTHENON,
            "Owl-crested strategist of Olympus demanding true mastery of logic.",
            "#5CC8F2"
    ),
    ZEUS(
            DifficultyLevel.HARD, 7, 10,
            "Zeus", "King of Mount Olympus", "FINAL BOSS",
            "Master Thunderbolt", AttackVfx.LIGHTNING_STRIKE, BackdropTheme.MOUNT_OLYMPUS,
            "Sovereign of sky and storm — only flawless Java tracing survives his wrath.",
            "#FFE066"
    );

    public enum AttackVfx {
        SPEAR_LUNGE,
        HEAVY_CLEAVE,
        ARROW_VOLLEY,
        CLUB_SHOCKWAVE,
        GOLDEN_THRUST,
        GORGON_BEAM,
        RETRIBUTION_SLASH,
        WISDOM_LANCE,
        LIGHTNING_STRIKE
    }

    public enum BackdropTheme {
        GATES_OF_TROY,
        MYCENAEAN_CAMP,
        WOODEN_HORSE,
        NEMEAN_RUINS,
        SCAMANDER_PLAINS,
        GORGON_CAVERN,
        BRIDGE_OF_FATE,
        CLOUD_PARTHENON,
        MOUNT_OLYMPUS
    }

    private final DifficultyLevel level;
    private final int startStage;
    private final int endStage;
    private final String displayName;
    private final String title;
    private final String rankBadge;
    private final String attackName;
    private final AttackVfx attackVfx;
    private final BackdropTheme backdropTheme;
    private final String lore;
    private final String auraHex;

    EnemyDefinition(DifficultyLevel level,
                    int startStage,
                    int endStage,
                    String displayName,
                    String title,
                    String rankBadge,
                    String attackName,
                    AttackVfx attackVfx,
                    BackdropTheme backdropTheme,
                    String lore,
                    String auraHex) {
        this.level = level;
        this.startStage = startStage;
        this.endStage = endStage;
        this.displayName = displayName;
        this.title = title;
        this.rankBadge = rankBadge;
        this.attackName = attackName;
        this.attackVfx = attackVfx;
        this.backdropTheme = backdropTheme;
        this.lore = lore;
        this.auraHex = auraHex;
    }

    public DifficultyLevel getLevel() {
        return level;
    }

    public int getStartStage() {
        return startStage;
    }

    public int getEndStage() {
        return endStage;
    }

    public String getStageRangeLabel() {
        return "Stages " + startStage + "-" + endStage;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getTitle() {
        return title;
    }

    public String getRankBadge() {
        return rankBadge;
    }

    public String getAttackName() {
        return attackName;
    }

    public AttackVfx getAttackVfx() {
        return attackVfx;
    }

    public BackdropTheme getBackdropTheme() {
        return backdropTheme;
    }

    public String getLore() {
        return lore;
    }

    public String getAuraHex() {
        return auraHex;
    }

    /** Total hits needed to defeat this enemy (3 for stages 1-3 & 4-6; 4 for stages 7-10). */
    public int getMaxPhaseHp() {
        return (endStage - startStage) + 1;
    }

    public int getRemainingPhaseHp(int currentStage) {
        int clamped = Math.max(startStage, Math.min(endStage, currentStage));
        return (endStage - clamped) + 1;
    }

    public boolean isBoss() {
        return rankBadge.contains("BOSS");
    }

    public static EnemyDefinition forStage(DifficultyLevel level, int stage) {
        for (EnemyDefinition enemy : values()) {
            if (enemy.level == level && stage >= enemy.startStage && stage <= enemy.endStage) {
                return enemy;
            }
        }
        throw new IllegalArgumentException("No enemy defined for level " + level + ", stage " + stage);
    }

    public static List<EnemyDefinition> forLevel(DifficultyLevel level) {
        return Arrays.stream(values())
                .filter(e -> e.level == level)
                .toList();
    }
}
