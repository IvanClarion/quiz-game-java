// Olympus Trials: Java Odyssey — Domain Data, Syntax Highlighter & Leaderboard Storage

window.OlympusData = (() => {
    const MAX_HALF_HEARTS = 10; // 5.0 full hearts
    const STAGES_PER_LEVEL = 10;
    const MAX_NAME_LENGTH = 20;
    const MAX_LEADERBOARD_ENTRIES = 25;
    const SAVE_KEY = "olympus_trials_save_v1";

    const LEVELS = [
        {
            id: "EASY",
            levelNumber: 1,
            difficultyName: "EASY",
            tierTitle: "Mortal Warriors",
            actTitle: "ACT I — SIEGE OF TROY",
            topicLabel: "Basic Java",
            damageHalfHearts: 2, // -1.0 HP
            damageFormatted: "-1.0",
            questionTimeSeconds: 30,
            timeLimitLabel: "30s",
            questionResource: "questions/level1_basic.json",
            bgmKey: "LEVEL_1",
            accentHex: "#E5A93C"
        },
        {
            id: "MEDIUM",
            levelNumber: 2,
            difficultyName: "MEDIUM",
            tierTitle: "Hybrid Gods",
            actTitle: "ACT II — TRIAL OF DEMIGODS",
            topicLabel: "Intermediate Java",
            damageHalfHearts: 3, // -1.5 HP
            damageFormatted: "-1.5",
            questionTimeSeconds: 60,
            timeLimitLabel: "60s",
            questionResource: "questions/level2_intermediate.json",
            bgmKey: "LEVEL_2",
            accentHex: "#4AC9B0"
        },
        {
            id: "HARD",
            levelNumber: 3,
            difficultyName: "HARD",
            tierTitle: "The Full Gods",
            actTitle: "ACT III — WRATH OF OLYMPUS",
            topicLabel: "Java Output Tracing",
            damageHalfHearts: 4, // -2.0 HP
            damageFormatted: "-2.0",
            questionTimeSeconds: 120,
            timeLimitLabel: "2 min",
            questionResource: "questions/level3_tracing.json",
            bgmKey: "LEVEL_3",
            accentHex: "#B978F5"
        }
    ];

    const ENEMIES = [
        // Level 1: Easy — Mortal Warriors (-1.0 HP)
        {
            id: "TROJAN_WARRIOR", levelIndex: 0, startStage: 1, endStage: 3,
            displayName: "Trojan Warrior", title: "Spearman of Ilium", rankBadge: "WARRIOR",
            attackName: "Bronze Spear Thrust", attackVfx: "SPEAR_LUNGE", backdropTheme: "GATES_OF_TROY",
            lore: "A bronze-clad sentinel defending the ancient gates of Troy.", auraHex: "#D97736"
        },
        {
            id: "AGAMEMNON", levelIndex: 0, startStage: 4, endStage: 6,
            displayName: "Agamemnon", title: "King of Mycenae", rankBadge: "PRE-BOSS",
            attackName: "Royal Bronze Cleave", attackVfx: "HEAVY_CLEAVE", backdropTheme: "MYCENAEAN_CAMP",
            lore: "Warlord of Mycenae wearing the gleaming golden death mask.", auraHex: "#E05252"
        },
        {
            id: "ODYSSEUS", levelIndex: 0, startStage: 7, endStage: 10,
            displayName: "Odysseus", title: "Cunning King of Ithaca", rankBadge: "LEVEL BOSS",
            attackName: "Volley of Eurytus", attackVfx: "ARROW_VOLLEY", backdropTheme: "WOODEN_HORSE",
            lore: "Master tactician of the Trojan Horse, armed with the Great Bow.", auraHex: "#4A9AE8"
        },
        // Level 2: Medium — Hybrid Gods (-1.5 HP)
        {
            id: "HERACLES", levelIndex: 1, startStage: 1, endStage: 3,
            displayName: "Heracles", title: "Champion of Twelve Labors", rankBadge: "HYBRID GOD",
            attackName: "Nemean Club Slam", attackVfx: "CLUB_SHOCKWAVE", backdropTheme: "NEMEAN_RUINS",
            lore: "Demigod draped in the impervious hide of the Nemean Lion.", auraHex: "#C99142"
        },
        {
            id: "ACHILLES", levelIndex: 1, startStage: 4, endStage: 6,
            displayName: "Achilles", title: "Swift-Footed Myrmidon", rankBadge: "PRE-BOSS",
            attackName: "Hephaestus Twin Thrust", attackVfx: "GOLDEN_THRUST", backdropTheme: "SCAMANDER_PLAINS",
            lore: "Blazing golden demigod tempered in the River Styx.", auraHex: "#F0C43E"
        },
        {
            id: "PERSEUS", levelIndex: 1, startStage: 7, endStage: 10,
            displayName: "Perseus", title: "Slayer of Medusa", rankBadge: "LEVEL BOSS",
            attackName: "Gorgon Aegis Gaze", attackVfx: "GORGON_BEAM", backdropTheme: "GORGON_CAVERN",
            lore: "Hero of winged sandals bearing the Harpe blade and Medusa's mirrored shield.", auraHex: "#42C79A"
        },
        // Level 3: Hard — The Full Gods (-2.0 HP)
        {
            id: "NEMESIS", levelIndex: 2, startStage: 1, endStage: 3,
            displayName: "Nemesis", title: "Goddess of Retribution", rankBadge: "FULL GOD",
            attackName: "Scales of Hubris", attackVfx: "RETRIBUTION_SLASH", backdropTheme: "BRIDGE_OF_FATE",
            lore: "Winged arbiter of fate who punishes every flawed output trace.", auraHex: "#A864F5"
        },
        {
            id: "ATHENA", levelIndex: 2, startStage: 4, endStage: 6,
            displayName: "Athena", title: "Goddess of Wisdom & War", rankBadge: "PRE-BOSS",
            attackName: "Aegis Radiant Lance", attackVfx: "WISDOM_LANCE", backdropTheme: "CLOUD_PARTHENON",
            lore: "Owl-crested strategist of Olympus demanding true mastery of logic.", auraHex: "#5CC8F2"
        },
        {
            id: "ZEUS", levelIndex: 2, startStage: 7, endStage: 10,
            displayName: "Zeus", title: "King of Mount Olympus", rankBadge: "FINAL BOSS",
            attackName: "Master Thunderbolt", attackVfx: "LIGHTNING_STRIKE", backdropTheme: "MOUNT_OLYMPUS",
            lore: "Sovereign of sky and storm — only flawless Java tracing survives his wrath.", auraHex: "#FFE066"
        }
    ];

    function getEnemyForStage(levelIndex, stage) {
        return ENEMIES.find(e => e.levelIndex === levelIndex && stage >= e.startStage && stage <= e.endStage);
    }

    function getEnemiesForLevel(levelIndex) {
        return ENEMIES.filter(e => e.levelIndex === levelIndex);
    }

    function getMaxPhaseHp(enemy) {
        return (enemy.endStage - enemy.startStage) + 1;
    }

    function getRemainingPhaseHp(enemy, stage) {
        const clamped = Math.max(enemy.startStage, Math.min(enemy.endStage, stage));
        return (enemy.endStage - clamped) + 1;
    }

    function isBoss(enemy) {
        return enemy.rankBadge.includes("BOSS");
    }

    // ---------- Java Syntax Highlighter ----------
    const JAVA_KEYWORDS = new Set([
        "abstract", "boolean", "break", "byte", "case", "catch", "char", "class",
        "continue", "default", "do", "double", "else", "enum", "extends", "false",
        "final", "finally", "float", "for", "if", "implements", "import", "instanceof",
        "int", "interface", "long", "new", "null", "package", "private", "protected",
        "public", "return", "short", "static", "super", "switch", "this", "throw",
        "throws", "true", "try", "void", "while"
    ]);

    function escapeHtml(s) {
        return s.replace(/&/g, "&amp;").replace(/</g, "&lt;").replace(/>/g, "&gt;");
    }

    function highlightJava(code) {
        const tokenRe = /(\/\/[^\n]*)|("(?:\\.|[^"\\])*")|('(?:\\.|[^'\\])*')|(\b\d+(?:\.\d+)?\b)|(\b[A-Za-z_][A-Za-z0-9_]*\b)|([^A-Za-z0-9_"'/]+|\/)/g;
        return code.split(/\r?\n/).map((line, i) => {
            const ln = `<span class="tok-ln">${String(i + 1).padStart(2, " ")} │ </span>`;
            const body = line.replace(tokenRe, (m, cmt, str, chr, num, word) => {
                const esc = escapeHtml(m);
                if (cmt) return `<span class="tok-cmt">${esc}</span>`;
                if (str || chr) return `<span class="tok-str">${esc}</span>`;
                if (num) return `<span class="tok-num">${esc}</span>`;
                if (word) {
                    if (JAVA_KEYWORDS.has(word)) return `<span class="tok-kw">${esc}</span>`;
                    if (word[0] >= "A" && word[0] <= "Z") return `<span class="tok-type">${esc}</span>`;
                }
                return esc;
            });
            return ln + body;
        }).join("\n");
    }

    // ---------- Save Data & Leaderboards (Full Play Only) ----------
    function sanitizeName(raw) {
        if (!raw) return "";
        return raw.trim().replace(/\s+/g, " ").slice(0, MAX_NAME_LENGTH).trim();
    }

    function rankComparator(a, b) {
        if (b.score !== a.score) return b.score - a.score;
        if (b.highestLevel !== a.highestLevel) return b.highestLevel - a.highestLevel;
        if (Boolean(b.clearedAll) !== Boolean(a.clearedAll)) return b.clearedAll ? 1 : -1;
        return (a.timestamp || 0) - (b.timestamp || 0);
    }

    function highestLevelDisplay(entry) {
        const names = { 1: "Level 1 (Easy)", 2: "Level 2 (Medium)", 3: "Level 3 (Hard)" };
        const base = names[entry.highestLevel] || `Level ${entry.highestLevel}`;
        return entry.clearedAll ? `${base} ★` : base;
    }

    function defaultSave() {
        return {
            highScore: 0,
            highestLevelReached: 1,
            victories: 0,
            bestStreak: 0,
            lastPlayerName: "",
            leaderboard: []
        };
    }

    function loadSave() {
        try {
            const raw = localStorage.getItem(SAVE_KEY);
            if (!raw) return defaultSave();
            const parsed = Object.assign(defaultSave(), JSON.parse(raw));
            if (!Array.isArray(parsed.leaderboard)) parsed.leaderboard = [];
            parsed.leaderboard.sort(rankComparator);
            return parsed;
        } catch {
            return defaultSave();
        }
    }

    function persistSave(data) {
        try {
            localStorage.setItem(SAVE_KEY, JSON.stringify(data));
        } catch {
            // Ignore storage quota errors in restricted browsing modes
        }
    }

    const SaveStore = {
        data: loadSave(),

        recordFullPlayRun(rawName, score, highestLevel, bestStreak, victory) {
            const cleanName = sanitizeName(rawName) || "Hoplite";
            this.data.lastPlayerName = cleanName;
            if (score > this.data.highScore) this.data.highScore = score;
            if (highestLevel > this.data.highestLevelReached) this.data.highestLevelReached = highestLevel;
            if (bestStreak > this.data.bestStreak) this.data.bestStreak = bestStreak;
            if (victory) this.data.victories += 1;

            const entry = {
                name: cleanName,
                score: Math.max(0, score),
                highestLevel: Math.max(1, Math.min(3, highestLevel)),
                clearedAll: Boolean(victory),
                timestamp: Date.now()
            };
            this.data.leaderboard.push(entry);
            this.data.leaderboard.sort(rankComparator);
            if (this.data.leaderboard.length > MAX_LEADERBOARD_ENTRIES) {
                this.data.leaderboard = this.data.leaderboard.slice(0, MAX_LEADERBOARD_ENTRIES);
            }
            persistSave(this.data);
            const idx = this.data.leaderboard.indexOf(entry);
            return idx >= 0 ? idx + 1 : -1;
        },

        getLeaderboard() {
            return this.data.leaderboard;
        },

        getLastPlayerName() {
            return this.data.lastPlayerName || "";
        }
    };

    return {
        MAX_HALF_HEARTS,
        STAGES_PER_LEVEL,
        MAX_NAME_LENGTH,
        LEVELS,
        ENEMIES,
        getEnemyForStage,
        getEnemiesForLevel,
        getMaxPhaseHp,
        getRemainingPhaseHp,
        isBoss,
        highlightJava,
        sanitizeName,
        highestLevelDisplay,
        SaveStore
    };
})();
