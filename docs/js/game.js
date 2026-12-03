// Olympus Trials: Java Odyssey — Web Edition State Engine & Screen Controller

(() => {
    const D = window.OlympusData;
    const Sprites = window.OlympusSprites;
    const AudioMgr = window.OlympusAudio;
    const Arena = window.OlympusArena;

    const CHOICE_KEYS = ["A", "B", "C", "D"];
    const AUTO_ADVANCE_CORRECT_MS = 1150;
    const AUTO_ADVANCE_DRAMATIC_MS = 1750;

    // ---------- DOM References ----------
    const screens = {
        title: document.getElementById("screen-title"),
        intro: document.getElementById("screen-intro"),
        battle: document.getElementById("screen-battle"),
        levelComplete: document.getElementById("screen-level-complete"),
        end: document.getElementById("screen-end")
    };

    const modals = {
        name: document.getElementById("modal-name"),
        leaderboard: document.getElementById("modal-leaderboard"),
        bestiary: document.getElementById("modal-bestiary")
    };

    const titleCanvas = document.getElementById("title-canvas");
    const battleCanvas = document.getElementById("battle-canvas");
    const arenaWrap = document.getElementById("arena-wrap");

    const titleShowcase = Arena.createTitleShowcase(titleCanvas);
    const battleArena = Arena.createBattleArena(battleCanvas);

    // ---------- Question Repository ----------
    const banks = [[], [], []];
    const decks = [[], [], []];

    function shuffle(arr) {
        const copy = arr.slice();
        for (let i = copy.length - 1; i > 0; i--) {
            const j = Math.floor(Math.random() * (i + 1));
            [copy[i], copy[j]] = [copy[j], copy[i]];
        }
        return copy;
    }

    async function loadAllQuestionBanks() {
        await Promise.all(D.LEVELS.map(async (lvl, idx) => {
            const resp = await fetch(lvl.questionResource);
            if (!resp.ok) throw new Error(`Failed to load ${lvl.questionResource}`);
            banks[idx] = await resp.json();
            decks[idx] = shuffle(banks[idx]);
        }));
    }

    function resetDecks(singleIndex = null) {
        if (singleIndex !== null) {
            decks[singleIndex] = shuffle(banks[singleIndex]);
        } else {
            for (let i = 0; i < banks.length; i++) decks[i] = shuffle(banks[i]);
        }
    }

    function nextQuestion(levelIndex) {
        if (!decks[levelIndex] || decks[levelIndex].length === 0) {
            decks[levelIndex] = shuffle(banks[levelIndex]);
        }
        return decks[levelIndex].shift();
    }

    // ---------- Game State ----------
    const state = {
        levelIndex: 0,
        stage: 1,
        halfHearts: D.MAX_HALF_HEARTS,
        playerName: "JAVA HOPLITE",
        practiceMode: false,
        highestLevelReached: 1,
        score: 0,
        streak: 0,
        bestStreak: 0,
        totalAnswered: 0,
        totalCorrect: 0,
        levelAnswered: 0,
        levelCorrect: 0,
        levelDamageHalfHearts: 0,
        awaitingNextLevel: false,
        gameOver: false,
        victory: false
    };

    let activeScreen = "title";
    let activeQuestion = null;
    let awaitingAnswer = false;
    let lastRecordedRank = -1;

    // Timers
    let qTimerRaf = null;
    let qTimerStart = 0;
    let qTimerDurationSec = 30;
    let autoAdvanceRaf = null;
    let autoAdvanceStart = 0;
    let autoAdvanceDurationMs = 1150;
    let autoAdvanceCallback = null;

    function currentLevel() { return D.LEVELS[state.levelIndex]; }
    function currentEnemy() { return D.getEnemyForStage(state.levelIndex, state.stage); }
    function overallAccuracy() { return state.totalAnswered === 0 ? 100 : (state.totalCorrect * 100) / state.totalAnswered; }
    function levelAccuracy() { return state.levelAnswered === 0 ? 100 : (state.levelCorrect * 100) / state.levelAnswered; }

    function olympusRank() {
        const acc = overallAccuracy();
        if (state.victory && acc >= 92) return "S — CHAMPION OF OLYMPUS";
        if (state.victory && acc >= 80) return "A — HERO OF THE AEGEAN";
        if (state.victory) return "B — VICTOR OF THE TRIALS";
        return "C — FALLEN WARRIOR";
    }

    function resetLevelStats(levelIdx) {
        state.levelIndex = levelIdx;
        state.stage = 1;
        state.highestLevelReached = Math.max(state.highestLevelReached, levelIdx + 1);
        state.halfHearts = D.MAX_HALF_HEARTS;
        state.levelAnswered = 0;
        state.levelCorrect = 0;
        state.levelDamageHalfHearts = 0;
        state.awaitingNextLevel = false;
        state.gameOver = false;
        state.victory = false;
    }

    function startFullPlay(name) {
        state.practiceMode = false;
        state.playerName = D.sanitizeName(name) || "JAVA HOPLITE";
        state.highestLevelReached = 1;
        state.score = 0;
        state.streak = 0;
        state.bestStreak = 0;
        state.totalAnswered = 0;
        state.totalCorrect = 0;
        resetLevelStats(0);
        resetDecks();
        showLevelIntro();
    }

    function startPracticeLevel(levelIdx) {
        state.practiceMode = true;
        state.playerName = "PRACTICE";
        state.highestLevelReached = levelIdx + 1;
        state.score = 0;
        state.streak = 0;
        state.bestStreak = 0;
        state.totalAnswered = 0;
        state.totalCorrect = 0;
        resetLevelStats(levelIdx);
        resetDecks();
        showLevelIntro();
    }

    function submitChoiceOrTimeout(selectedIndex) {
        const enemyBefore = currentEnemy();
        const lvl = currentLevel();
        state.totalAnswered++;
        state.levelAnswered++;

        const timedOut = selectedIndex < 0;
        const correct = !timedOut && selectedIndex === activeQuestion.correctIndex;

        if (correct) {
            state.totalCorrect++;
            state.levelCorrect++;
            state.streak++;
            state.bestStreak = Math.max(state.bestStreak, state.streak);
            const pointsEarned = (100 * lvl.levelNumber) + (state.streak * 25);
            state.score += pointsEarned;

            const enemyDefeated = state.stage === enemyBefore.endStage;
            let levelCompleted = false;
            let gameVictory = false;
            let enemyAfter = enemyBefore;

            if (state.stage === D.STAGES_PER_LEVEL) {
                if (state.levelIndex === D.LEVELS.length - 1) {
                    state.victory = true;
                    gameVictory = true;
                } else {
                    state.awaitingNextLevel = true;
                    levelCompleted = true;
                }
            } else {
                state.stage++;
                enemyAfter = currentEnemy();
            }

            return {
                correct: true, timedOut: false, selectedIndex,
                correctIndex: activeQuestion.correctIndex,
                explanation: activeQuestion.explanation,
                damageHalfHearts: 0, damageFormatted: "-0.0",
                halfHeartsAfter: state.halfHearts,
                enemyBefore, enemyAfter, enemyDefeated,
                levelCompleted, gameVictory, gameOver: false,
                pointsEarned, currentStreak: state.streak
            };
        } else {
            state.streak = 0;
            const dmg = lvl.damageHalfHearts;
            state.halfHearts = Math.max(0, state.halfHearts - dmg);
            state.levelDamageHalfHearts += dmg;
            if (state.halfHearts === 0) state.gameOver = true;

            return {
                correct: false, timedOut, selectedIndex,
                correctIndex: activeQuestion.correctIndex,
                explanation: activeQuestion.explanation,
                damageHalfHearts: dmg, damageFormatted: lvl.damageFormatted,
                halfHeartsAfter: state.halfHearts,
                enemyBefore, enemyAfter: enemyBefore, enemyDefeated: false,
                levelCompleted: false, gameVictory: false, gameOver: state.gameOver,
                pointsEarned: 0, currentStreak: 0
            };
        }
    }

    // ---------- Screen Switching ----------
    function switchScreen(name) {
        stopQuestionTimer();
        cancelAutoAdvance();
        titleShowcase.stop();
        battleArena.stop();
        Object.entries(screens).forEach(([k, el]) => {
            el.classList.toggle("active", k === name);
        });
        activeScreen = name;
    }

    function updateSoundButtons() {
        const m = AudioMgr.isMuted();
        document.getElementById("btn-title-sound").textContent = m ? "🔇 SOUND: OFF" : "🔊 SOUND: ON";
        document.getElementById("btn-battle-sound").textContent = m ? "🔇 MUTED" : "🔊 SFX ON";
    }

    // ---------- 1. Title Screen ----------
    function buildTitleUI() {
        const grid = document.getElementById("title-level-cards");
        grid.innerHTML = "";
        D.LEVELS.forEach((lvl, idx) => {
            const card = document.createElement("div");
            card.className = "stone-card level-card";
            const foesHtml = D.getEnemiesForLevel(idx)
                .map(e => `• Stages ${e.startStage}-${e.endStage}: ${e.displayName} (${e.rankBadge})`)
                .join("<br/>");
            card.innerHTML = `
                <div class="level-card-header" style="color:${lvl.accentHex}">LEVEL ${lvl.levelNumber} • ${lvl.difficultyName}</div>
                <div class="level-card-tier">${lvl.tierTitle} (${lvl.topicLabel})</div>
                <div class="level-card-dmg">Hit: ${lvl.damageFormatted} HP &nbsp;•&nbsp; Timer: ${lvl.timeLimitLabel} / question</div>
                <div class="level-card-foes">${foesHtml}</div>
                <button class="mini-btn">TRIAL / PRACTICE LEVEL ${lvl.levelNumber} (UNRANKED)</button>
            `;
            card.querySelector("button").addEventListener("click", () => {
                AudioMgr.playSfx("UI_CLICK");
                startPracticeLevel(idx);
            });
            grid.appendChild(card);
        });

        // Build Bestiary Roster once
        const roster = document.getElementById("bestiary-roster");
        roster.innerHTML = "";
        for (const e of D.ENEMIES) {
            const lvl = D.LEVELS[e.levelIndex];
            const item = document.createElement("div");
            item.className = "bestiary-item";
            const icon = document.createElement("canvas");
            icon.width = 44; icon.height = 48;
            const ctx = icon.getContext("2d");
            ctx.imageSmoothingEnabled = false;
            ctx.drawImage(Sprites.getEnemy(e.id).idleA, 2, 2, 40, 44);

            const info = document.createElement("div");
            info.innerHTML = `
                <div class="bestiary-title" style="color:${e.auraHex}">L${lvl.levelNumber} • Stages ${e.startStage}-${e.endStage} — ${e.displayName} (${e.rankBadge})</div>
                <div class="bestiary-desc">${e.lore} [Signature: ${e.attackName}, ${lvl.damageFormatted} HP]</div>
            `;
            item.append(icon, info);
            roster.appendChild(item);
        }
    }

    function refreshTitleRecords() {
        const d = D.SaveStore.data;
        document.getElementById("title-records").textContent =
            `BEST SCORE: ${d.highScore.toLocaleString()}   •   BEST STREAK: ${d.bestStreak}   •   OLYMPUS VICTORIES: ${d.victories}`;
        updateSoundButtons();
    }

    function showTitle() {
        hideAllModals();
        switchScreen("title");
        refreshTitleRecords();
        titleShowcase.start();
        AudioMgr.playBgm("MENU");
    }

    // ---------- Modals: Name Entry, Leaderboards, Bestiary ----------
    function hideAllModals() {
        Object.values(modals).forEach(m => m.classList.add("hidden"));
    }

    function openNameEntryModal() {
        hideAllModals();
        const input = document.getElementById("input-warrior-name");
        const err = document.getElementById("name-error");
        input.value = D.SaveStore.getLastPlayerName();
        err.classList.add("hidden");
        modals.name.classList.remove("hidden");
        setTimeout(() => { input.focus(); input.select(); }, 20);
    }

    function submitNameEntry() {
        const input = document.getElementById("input-warrior-name");
        const err = document.getElementById("name-error");
        const clean = D.sanitizeName(input.value);
        if (!clean) {
            err.classList.remove("hidden");
            input.focus();
            return;
        }
        AudioMgr.playSfx("UI_CLICK");
        modals.name.classList.add("hidden");
        startFullPlay(clean);
    }

    function openLeaderboardModal(highlightRank = -1) {
        hideAllModals();
        const rowsEl = document.getElementById("lb-rows");
        rowsEl.innerHTML = "";
        const entries = D.SaveStore.getLeaderboard();

        if (entries.length === 0) {
            rowsEl.innerHTML = `<div class="lb-empty">No Full Play warriors ranked yet.<br/>Click "BEGIN FULL ODYSSEY" and enter your name to claim Rank #1!</div>`;
        } else {
            entries.forEach((entry, i) => {
                const rank = i + 1;
                const row = document.createElement("div");
                row.className = "lb-row" + (rank === highlightRank ? " highlight" : "");
                const rankText = rank === 1 ? "🥇 #1" : (rank === 2 ? "🥈 #2" : (rank === 3 ? "🥉 #3" : `#${rank}`));
                const rankCol = rank === 1 ? "#FFE169" : (rank === 2 ? "#DCE3F0" : (rank === 3 ? "#E39B62" : "#B8ACC9"));
                const lvlCol = entry.highestLevel === 3 ? "#C78CFF" : (entry.highestLevel === 2 ? "#4AC9B0" : "#E5A93C");
                row.innerHTML = `
                    <span style="color:${rankCol};font-weight:700">${rankText}</span>
                    <span style="color:${rank === highlightRank ? "#FFF6D6" : "#F3EAD8"};font-weight:700">${escapeText(entry.name)}</span>
                    <span style="color:#64F5B8;font-weight:700">${entry.score.toLocaleString()}</span>
                    <span style="color:${lvlCol}">${D.highestLevelDisplay(entry)}</span>
                `;
                rowsEl.appendChild(row);
            });
        }
        modals.leaderboard.classList.remove("hidden");
    }

    function escapeText(s) {
        return s.replace(/&/g, "&amp;").replace(/</g, "&lt;").replace(/>/g, "&gt;");
    }

    // ---------- 2. Level Intro Screen ----------
    function showLevelIntro() {
        switchScreen("intro");
        const lvl = currentLevel();
        document.getElementById("intro-act-badge").textContent = lvl.actTitle;
        document.getElementById("intro-title").textContent = `LEVEL ${lvl.levelNumber}: ${lvl.tierTitle.toUpperCase()}`;
        document.getElementById("intro-meta").textContent =
            `DIFFICULTY: ${lvl.difficultyName}   •   TOPIC: ${lvl.topicLabel.toUpperCase()}   •   HIT: ${lvl.damageFormatted} HP   •   TIMER: ${lvl.timeLimitLabel.toUpperCase()} / QUESTION`;

        const row = document.getElementById("intro-enemies");
        row.innerHTML = "";
        for (const e of D.getEnemiesForLevel(state.levelIndex)) {
            const card = document.createElement("div");
            card.className = "stone-card enemy-preview-card";
            const stageTag = document.createElement("div");
            stageTag.style.cssText = `font-family:Consolas,monospace;font-weight:700;font-size:11px;color:${e.auraHex}`;
            stageTag.textContent = `STAGES ${e.startStage}-${e.endStage}  •  ${e.rankBadge}`;

            const c = document.createElement("canvas");
            c.width = 108; c.height = 118;
            const ctx = c.getContext("2d");
            ctx.imageSmoothingEnabled = false;
            ctx.drawImage(Sprites.getEnemy(e.id).idleA, 6, 4, 96, 108);

            const name = document.createElement("div");
            name.className = "enemy-preview-name";
            name.textContent = e.displayName;

            const sub = document.createElement("div");
            sub.className = "enemy-preview-sub";
            sub.textContent = e.title;

            const lore = document.createElement("div");
            lore.className = "enemy-preview-lore";
            lore.textContent = e.lore;

            const pill = document.createElement("div");
            pill.className = "badge-pill";
            pill.textContent = `Hits to Defeat: ${D.getMaxPhaseHp(e)}  •  ${e.attackName}`;

            card.append(stageTag, c, name, sub, lore, pill);
            row.appendChild(card);
        }
        AudioMgr.playBgm(lvl.bgmKey);
    }

    // ---------- 3. Battle Screen ----------
    function enterBattle() {
        switchScreen("battle");
        battleArena.clearEffects();
        battleArena.start();
        AudioMgr.playBgm(currentLevel().bgmKey);
        loadNextBattleQuestion();
    }

    function loadNextBattleQuestion() {
        stopQuestionTimer();
        cancelAutoAdvance();

        activeQuestion = nextQuestion(state.levelIndex);
        awaitingAnswer = true;

        const lvl = currentLevel();
        const enemy = currentEnemy();
        battleArena.syncFromState({
            level: lvl,
            stage: state.stage,
            enemy,
            halfHearts: state.halfHearts,
            score: state.score,
            streak: state.streak,
            playerName: state.playerName,
            practiceMode: state.practiceMode
        });

        document.getElementById("battle-lore").textContent =
            `⚔ ${enemy.displayName} — ${enemy.title}  |  ${enemy.lore}`;
        document.getElementById("battle-topic").textContent =
            `${lvl.topicLabel.toUpperCase()}  •  ${activeQuestion.topic.toUpperCase()}`;
        document.getElementById("battle-stage").textContent =
            `STAGE ${state.stage} OF 10  •  ${enemy.displayName.toUpperCase()} (${D.getRemainingPhaseHp(enemy, state.stage)}/${D.getMaxPhaseHp(enemy)} HITS LEFT)`;
        document.getElementById("battle-damage").textContent = `MISS PENALTY: ${lvl.damageFormatted} HP`;
        document.getElementById("battle-prompt").textContent = activeQuestion.prompt;

        const codeWrap = document.getElementById("battle-code-wrap");
        const codeEl = document.getElementById("battle-code");
        if (activeQuestion.codeSnippet && activeQuestion.codeSnippet.trim().length > 0) {
            arenaWrap.classList.add("compact");
            codeEl.innerHTML = D.highlightJava(activeQuestion.codeSnippet);
            codeWrap.classList.remove("hidden");
            codeWrap.scrollTop = 0;
        } else {
            arenaWrap.classList.remove("compact");
            codeEl.innerHTML = "";
            codeWrap.classList.add("hidden");
        }

        const grid = document.getElementById("battle-choices");
        grid.innerHTML = "";
        activeQuestion.choices.forEach((choiceText, idx) => {
            const btn = document.createElement("button");
            btn.className = "choice-tablet";
            btn.textContent = `[${CHOICE_KEYS[idx]}]  ${choiceText}`;
            btn.addEventListener("click", () => handleChoiceSelected(idx));
            grid.appendChild(btn);
        });

        document.getElementById("battle-feedback").classList.add("hidden");
        updateSoundButtons();
        startQuestionTimer(lvl.questionTimeSeconds);
    }

    function handleChoiceSelected(idx) {
        if (!awaitingAnswer) return;
        stopQuestionTimer();
        awaitingAnswer = false;
        const result = submitChoiceOrTimeout(idx);
        showAnswerFeedback(result);
    }

    function handleQuestionTimeout() {
        stopQuestionTimer();
        if (!awaitingAnswer) return;
        awaitingAnswer = false;
        const result = submitChoiceOrTimeout(-1);
        showAnswerFeedback(result);
    }

    function showAnswerFeedback(res) {
        const btns = document.querySelectorAll("#battle-choices .choice-tablet");
        btns.forEach((btn, i) => {
            btn.disabled = true;
            if (i === res.correctIndex) btn.classList.add("choice-correct");
            else if (i === res.selectedIndex && !res.correct) btn.classList.add("choice-wrong");
        });

        const banner = document.getElementById("battle-feedback");
        const titleEl = document.getElementById("feedback-title");
        const bodyEl = document.getElementById("feedback-body");
        banner.classList.remove("hidden", "feedback-correct", "feedback-wrong");

        if (res.correct) {
            battleArena.triggerHeroStrike(res);
            AudioMgr.playSfx(res.enemyDefeated ? "ENEMY_DEFEATED" : "HERO_SLASH");
            banner.classList.add("feedback-correct");
            titleEl.style.color = "#64F5B8";

            if (res.gameVictory) {
                titleEl.textContent = `⚡ OLYMPUS CONQUERED! ZEUS FALLS BEFORE YOUR JAVA MASTERY! (+${res.pointsEarned} PTS)`;
            } else if (res.levelCompleted) {
                titleEl.textContent = `🏆 LEVEL BOSS ${res.enemyBefore.displayName.toUpperCase()} DEFEATED! AMBROSIA AWAITS! (+${res.pointsEarned} PTS)`;
            } else if (res.enemyDefeated) {
                titleEl.textContent = `⚔ ${res.enemyBefore.displayName.toUpperCase()} VANQUISHED! NEXT FOE: ${res.enemyAfter.displayName.toUpperCase()} (+${res.pointsEarned} PTS)`;
            } else {
                titleEl.textContent = `✓ DIRECT STRIKE ON ${res.enemyBefore.displayName.toUpperCase()}! (+${res.pointsEarned} PTS  •  STREAK x${res.currentStreak})`;
            }
        } else {
            battleArena.triggerEnemyStrike(res);
            AudioMgr.playSfx(res.enemyBefore.id === "ZEUS" ? "LIGHTNING_STRIKE" : "ENEMY_HIT");
            banner.classList.add("feedback-wrong");
            titleEl.style.color = "#FF788B";
            const atk = `${res.enemyBefore.displayName.toUpperCase()} STRIKES WITH ${res.enemyBefore.attackName.toUpperCase()}! (${res.damageFormatted} HP)`;
            titleEl.textContent = res.timedOut ? `⏱ TIME'S UP! ${atk}` : `✗ ${atk}`;
        }

        bodyEl.textContent = res.explanation;

        const delayMs = (!res.correct || res.enemyDefeated || res.levelCompleted || res.gameVictory || res.gameOver)
            ? AUTO_ADVANCE_DRAMATIC_MS
            : AUTO_ADVANCE_CORRECT_MS;
        startAutoAdvance(delayMs, advanceAfterFeedback);
    }

    function advanceAfterFeedback() {
        if (state.victory || state.gameOver) {
            lastRecordedRank = -1;
            if (!state.practiceMode) {
                lastRecordedRank = D.SaveStore.recordFullPlayRun(
                    state.playerName,
                    state.score,
                    state.highestLevelReached,
                    state.bestStreak,
                    state.victory
                );
            }
            showEndScreen();
        } else if (state.awaitingNextLevel) {
            showLevelComplete();
        } else {
            loadNextBattleQuestion();
        }
    }

    // ---------- Per-Question Timer (Green -> Yellow -> Red) ----------
    function applyTimerVisuals(remainingSec, fraction) {
        const clamped = Math.max(0, Math.min(1, fraction));
        const fill = document.getElementById("timer-fill");
        const caption = document.getElementById("timer-caption");
        const remEl = document.getElementById("timer-remaining");

        fill.style.width = `${(clamped * 100).toFixed(2)}%`;
        fill.classList.remove("timer-green", "timer-yellow", "timer-red");

        let colorHex, prefix;
        if (clamped > 0.50) {
            fill.classList.add("timer-green");
            colorHex = "#45F0A8";
            prefix = "⏳ TIME REMAINING";
        } else if (clamped > 0.25) {
            fill.classList.add("timer-yellow");
            colorHex = "#FFE066";
            prefix = "⏳ HALF TIME — HURRY!";
        } else {
            fill.classList.add("timer-red");
            colorHex = "#FF5C72";
            prefix = "🔥 ALMOST OUT OF TIME!";
        }

        const displaySec = Math.ceil(remainingSec);
        const mins = Math.floor(displaySec / 60);
        const secs = displaySec % 60;
        caption.textContent = prefix;
        remEl.textContent = `${mins}:${String(secs).padStart(2, "0")}`;
        remEl.style.color = colorHex;
    }

    function startQuestionTimer(totalSeconds) {
        stopQuestionTimer();
        qTimerDurationSec = totalSeconds;
        qTimerStart = performance.now();
        applyTimerVisuals(totalSeconds, 1);

        function tick(now) {
            if (!awaitingAnswer) { stopQuestionTimer(); return; }
            const elapsed = (now - qTimerStart) / 1000;
            const remaining = Math.max(0, qTimerDurationSec - elapsed);
            applyTimerVisuals(remaining, remaining / qTimerDurationSec);
            if (remaining <= 0) {
                handleQuestionTimeout();
                return;
            }
            qTimerRaf = requestAnimationFrame(tick);
        }
        qTimerRaf = requestAnimationFrame(tick);
    }

    function stopQuestionTimer() {
        if (qTimerRaf) { cancelAnimationFrame(qTimerRaf); qTimerRaf = null; }
    }

    // ---------- Auto-Advance Progress Timer ----------
    function startAutoAdvance(durationMs, callback) {
        cancelAutoAdvance();
        autoAdvanceDurationMs = durationMs;
        autoAdvanceStart = performance.now();
        autoAdvanceCallback = callback;
        const fill = document.getElementById("auto-advance-fill");
        fill.style.width = "0%";

        function tick(now) {
            const p = Math.min(1, (now - autoAdvanceStart) / autoAdvanceDurationMs);
            fill.style.width = `${(p * 100).toFixed(1)}%`;
            if (p >= 1) {
                const cb = autoAdvanceCallback;
                cancelAutoAdvance();
                if (cb) cb();
                return;
            }
            autoAdvanceRaf = requestAnimationFrame(tick);
        }
        autoAdvanceRaf = requestAnimationFrame(tick);
    }

    function skipAutoAdvance(playClick = true) {
        if (!autoAdvanceCallback) return;
        const cb = autoAdvanceCallback;
        cancelAutoAdvance();
        if (playClick) AudioMgr.playSfx("UI_CLICK");
        cb();
    }

    function cancelAutoAdvance() {
        if (autoAdvanceRaf) { cancelAnimationFrame(autoAdvanceRaf); autoAdvanceRaf = null; }
        autoAdvanceCallback = null;
    }

    // ---------- 4. Level Complete Screen (Ambrosia Full 5.0 HP Restore) ----------
    function showLevelComplete() {
        switchScreen("levelComplete");
        const cleared = currentLevel();
        const upcoming = D.LEVELS[state.levelIndex + 1];

        document.getElementById("lc-badge").textContent = `${cleared.actTitle}  •  COMPLETE`;
        document.getElementById("lc-title").textContent = `LEVEL ${cleared.levelNumber} CONQUERED!`;
        document.getElementById("lc-stats").textContent =
            `Level Accuracy: ${Math.round(levelAccuracy())}% (${state.levelCorrect}/${state.levelAnswered})   •   Damage Taken: ${(state.levelDamageHalfHearts / 2).toFixed(1)} HP   •   Total Score: ${state.score.toLocaleString()}   •   Best Streak: ${state.bestStreak}`;
        document.getElementById("lc-next").innerHTML =
            `Prepare for <strong>Level ${upcoming.levelNumber} — ${upcoming.tierTitle} (${upcoming.difficultyName})</strong>!<br/>Java Challenge: ${upcoming.topicLabel}  •  Hit Penalty: ${upcoming.damageFormatted} HP  •  Timer: ${upcoming.timeLimitLabel}/question.`;
        document.getElementById("btn-lc-proceed").textContent =
            `⚔  MARCH TO LEVEL ${upcoming.levelNumber}: ${upcoming.tierTitle.toUpperCase()}  [ENTER]`;

        // Draw Hero + 5 Gleaming Full Hearts
        const hCanvas = document.getElementById("lc-hero-canvas");
        const hCtx = hCanvas.getContext("2d");
        hCtx.imageSmoothingEnabled = false;
        hCtx.clearRect(0, 0, hCanvas.width, hCanvas.height);
        hCtx.drawImage(Sprites.getHero().idleA, 4, 4, 68, 76);

        const heartsCanvas = document.getElementById("lc-hearts-canvas");
        const fCtx = heartsCanvas.getContext("2d");
        fCtx.imageSmoothingEnabled = false;
        fCtx.clearRect(0, 0, heartsCanvas.width, heartsCanvas.height);
        for (let i = 0; i < 5; i++) {
            fCtx.drawImage(Sprites.hearts.FULL, 12 + i * 44, 6, 34, 32);
        }

        AudioMgr.playSfx("AMBROSIA_HEAL");
    }

    function proceedToNextLevel() {
        AudioMgr.playSfx("UI_CLICK");
        resetLevelStats(state.levelIndex + 1); // Full 5.0 HP restored!
        showLevelIntro();
    }

    // ---------- 5. End Screen ----------
    function showEndScreen() {
        switchScreen("end");
        AudioMgr.stopBgm();

        const emblem = document.getElementById("end-emblem-canvas");
        const ctx = emblem.getContext("2d");
        ctx.imageSmoothingEnabled = false;
        ctx.clearRect(0, 0, emblem.width, emblem.height);

        const retryBtn = document.getElementById("btn-end-retry");
        const fullBtn = document.getElementById("btn-end-full");
        const lbBtn = document.getElementById("btn-end-leaderboards");
        const lbStatus = document.getElementById("end-lb-status");

        if (state.victory) {
            document.getElementById("end-badge").textContent = "ALL 30 STAGES CONQUERED  •  ZEUS DEFEATED";
            document.getElementById("end-heading").textContent = "CHAMPION OF OLYMPUS!";
            document.getElementById("end-sub").textContent =
                "You mastered Basic Java, Intermediate OOP, and Full-God Output Tracing to claim Mount Olympus!";
            ctx.drawImage(Sprites.getHero().idleA, 16, 10, 98, 110);
            retryBtn.classList.add("hidden");
            fullBtn.className = "gold-btn";
            AudioMgr.playSfx("VICTORY_FANFARE");
        } else {
            const killer = currentEnemy();
            const lvl = currentLevel();
            document.getElementById("end-badge").textContent = `DEFEATED ON LEVEL ${lvl.levelNumber}  •  STAGE ${state.stage} / 10`;
            document.getElementById("end-heading").textContent = "FALLEN IN BATTLE";
            document.getElementById("end-sub").textContent =
                `${killer.displayName} (${killer.rankBadge}) overwhelmed your defenses with ${killer.attackName} (${lvl.damageFormatted} HP). Rise again with full 5.0 HP!`;
            ctx.drawImage(Sprites.getEnemy(killer.id).idleA, 16, 10, 98, 110);
            retryBtn.textContent = `↻  RETRY LEVEL ${lvl.levelNumber}`;
            retryBtn.classList.remove("hidden");
            fullBtn.className = "secondary-btn";
            AudioMgr.playSfx("GAME_OVER");
        }

        if (state.practiceMode) {
            lbStatus.textContent = "PRACTICE / TRIAL MODE  •  NOT RECORDED ON LEADERBOARDS";
            lbStatus.style.color = "#B8ACC9";
            lbStatus.style.borderColor = "#7D6234";
            lbBtn.classList.add("hidden");
        } else {
            const suffix = lastRecordedRank > 0 ? `RANK #${lastRecordedRank}` : "RECORDED";
            lbStatus.textContent = `🏆 FULL PLAY (${state.playerName})  •  LEADERBOARD ${suffix}`;
            lbStatus.style.color = "#64F5B8";
            lbStatus.style.borderColor = "#3CE09B";
            lbBtn.classList.remove("hidden");
        }

        document.getElementById("end-rank").textContent = `TITLE: ${olympusRank()}`;
        document.getElementById("end-stats").textContent =
            `Final Score: ${state.score.toLocaleString()}   •   Highest Level: ${state.highestLevelReached}   •   Accuracy: ${Math.round(overallAccuracy())}% (${state.totalCorrect}/${state.totalAnswered})   •   Best Streak: ${state.bestStreak}`;
    }

    // ---------- Event Wiring ----------
    function wireEvents() {
        document.getElementById("btn-full-play").addEventListener("click", () => {
            AudioMgr.playSfx("UI_CLICK");
            openNameEntryModal();
        });
        document.getElementById("btn-title-leaderboards").addEventListener("click", () => {
            AudioMgr.playSfx("UI_CLICK");
            openLeaderboardModal(-1);
        });
        document.getElementById("btn-title-bestiary").addEventListener("click", () => {
            AudioMgr.playSfx("UI_CLICK");
            hideAllModals();
            modals.bestiary.classList.remove("hidden");
        });
        document.getElementById("btn-title-sound").addEventListener("click", () => {
            AudioMgr.toggleMute();
            updateSoundButtons();
        });

        document.getElementById("btn-name-start").addEventListener("click", submitNameEntry);
        document.getElementById("btn-name-cancel").addEventListener("click", () => {
            AudioMgr.playSfx("UI_CLICK");
            modals.name.classList.add("hidden");
        });
        document.getElementById("input-warrior-name").addEventListener("keydown", e => {
            if (e.key === "Enter") { e.preventDefault(); submitNameEntry(); }
            if (e.key === "Escape") { modals.name.classList.add("hidden"); }
        });

        document.getElementById("btn-lb-close").addEventListener("click", () => {
            AudioMgr.playSfx("UI_CLICK");
            modals.leaderboard.classList.add("hidden");
        });
        document.getElementById("btn-bestiary-close").addEventListener("click", () => {
            AudioMgr.playSfx("UI_CLICK");
            modals.bestiary.classList.add("hidden");
        });

        document.getElementById("btn-enter-arena").addEventListener("click", () => {
            AudioMgr.playSfx("UI_CLICK");
            enterBattle();
        });

        document.getElementById("btn-battle-sound").addEventListener("click", () => {
            AudioMgr.toggleMute();
            updateSoundButtons();
        });
        document.getElementById("btn-battle-title").addEventListener("click", () => {
            AudioMgr.playSfx("UI_CLICK");
            showTitle();
        });
        document.getElementById("btn-skip-feedback").addEventListener("click", () => skipAutoAdvance(true));

        document.getElementById("btn-lc-proceed").addEventListener("click", proceedToNextLevel);

        document.getElementById("btn-end-retry").addEventListener("click", () => {
            AudioMgr.playSfx("UI_CLICK");
            state.streak = 0;
            resetLevelStats(state.levelIndex);
            resetDecks(state.levelIndex);
            showLevelIntro();
        });
        document.getElementById("btn-end-full").addEventListener("click", () => {
            AudioMgr.playSfx("UI_CLICK");
            showTitle();
            openNameEntryModal();
        });
        document.getElementById("btn-end-leaderboards").addEventListener("click", () => {
            AudioMgr.playSfx("UI_CLICK");
            openLeaderboardModal(lastRecordedRank);
        });
        document.getElementById("btn-end-title").addEventListener("click", () => {
            AudioMgr.playSfx("UI_CLICK");
            showTitle();
        });

        // Global keyboard shortcuts
        window.addEventListener("keydown", e => {
            const anyModalOpen = Object.values(modals).some(m => !m.classList.contains("hidden"));
            if (anyModalOpen) {
                if (e.key === "Escape") hideAllModals();
                return;
            }
            const k = e.key.toLowerCase();
            if (activeScreen === "battle") {
                if (k === "m") {
                    AudioMgr.toggleMute();
                    updateSoundButtons();
                    return;
                }
                if (awaitingAnswer && activeQuestion) {
                    const map = { "1": 0, "a": 0, "2": 1, "b": 1, "3": 2, "c": 2, "4": 3, "d": 3 };
                    if (k in map && map[k] < activeQuestion.choices.length) {
                        e.preventDefault();
                        handleChoiceSelected(map[k]);
                    }
                } else if (e.key === "Enter" || e.key === " ") {
                    e.preventDefault();
                    skipAutoAdvance(true);
                }
            } else if (activeScreen === "intro" && (e.key === "Enter" || e.key === " ")) {
                e.preventDefault();
                AudioMgr.playSfx("UI_CLICK");
                enterBattle();
            } else if (activeScreen === "levelComplete" && (e.key === "Enter" || e.key === " ")) {
                e.preventDefault();
                proceedToNextLevel();
            }
        });
    }

    // ---------- Boot ----------
    async function boot() {
        buildTitleUI();
        wireEvents();
        try {
            await loadAllQuestionBanks();
        } catch (err) {
            console.error(err);
            alert("Unable to load question JSON files. Serve this folder over HTTP/HTTPS (e.g. GitHub Pages or a local web server).");
        }
        showTitle();
    }

    boot();
})();
