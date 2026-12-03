// Olympus Trials: Java Odyssey — HTML5 WAV BGM + Web Audio Procedural 8-Bit SFX

window.OlympusAudio = (() => {
    const BGM_PATHS = {
        MENU: "audio/menu-bg-music.wav",
        LEVEL_1: "audio/level-1-phase.wav",
        LEVEL_2: "audio/level-2-phase.wav",
        LEVEL_3: "audio/level-3-phase.wav"
    };

    let muted = false;
    let activeTrackKey = null;
    let bgmEl = null;
    let audioCtx = null;

    function ensureAudioCtx() {
        if (!audioCtx) {
            const Ctx = window.AudioContext || window.webkitAudioContext;
            if (Ctx) audioCtx = new Ctx();
        }
        if (audioCtx && audioCtx.state === "suspended") {
            audioCtx.resume().catch(() => {});
        }
        return audioCtx;
    }

    function unlockAndResumeBgm() {
        ensureAudioCtx();
        if (!muted && activeTrackKey && bgmEl && bgmEl.paused) {
            bgmEl.play().catch(() => {});
        }
    }

    // Unlock audio on the very first user gesture to comply with browser autoplay policies
    ["pointerdown", "keydown"].forEach(evt => {
        window.addEventListener(evt, unlockAndResumeBgm, { passive: true });
    });

    function playBgm(trackKey) {
        if (!trackKey || !BGM_PATHS[trackKey]) {
            stopBgm();
            return;
        }
        if (trackKey === activeTrackKey && bgmEl) {
            if (!muted && bgmEl.paused) {
                bgmEl.play().catch(() => {});
            }
            return;
        }
        stopBgm();
        activeTrackKey = trackKey;
        bgmEl = new Audio(BGM_PATHS[trackKey]);
        bgmEl.loop = true;
        bgmEl.volume = 0.48;
        if (!muted) {
            bgmEl.play().catch(() => {
                // Will start cleanly on first click/key via unlockAndResumeBgm
            });
        }
    }

    function stopBgm() {
        if (bgmEl) {
            try {
                bgmEl.pause();
                bgmEl.currentTime = 0;
            } catch {}
            bgmEl = null;
        }
        activeTrackKey = null;
    }

    function setMuted(val) {
        muted = Boolean(val);
        if (bgmEl) {
            if (muted) {
                bgmEl.pause();
            } else {
                bgmEl.play().catch(() => {});
            }
        }
    }

    function toggleMute() {
        setMuted(!muted);
        if (!muted) playSfx("UI_CLICK");
        return muted;
    }

    // ---------- Procedural Retro 8-Bit Web Audio SFX ----------
    function scheduleTone(ctx, startTime, freqStart, freqEnd, durationSec, type, volume) {
        const osc = ctx.createOscillator();
        const gain = ctx.createGain();
        osc.type = type;
        osc.frequency.setValueAtTime(freqStart, startTime);
        if (freqEnd !== freqStart) {
            osc.frequency.linearRampToValueAtTime(freqEnd, startTime + durationSec);
        }
        gain.gain.setValueAtTime(0.001, startTime);
        gain.gain.linearRampToValueAtTime(volume, startTime + 0.01);
        gain.gain.exponentialRampToValueAtTime(0.001, startTime + durationSec);
        osc.connect(gain);
        gain.connect(ctx.destination);
        osc.start(startTime);
        osc.stop(startTime + durationSec + 0.01);
    }

    function scheduleNoise(ctx, startTime, durationSec, volume) {
        const length = Math.floor(ctx.sampleRate * durationSec);
        const buffer = ctx.createBuffer(1, length, ctx.sampleRate);
        const data = buffer.getChannelData(0);
        for (let i = 0; i < length; i++) {
            data[i] = (Math.random() * 2 - 1) * (1 - i / length);
        }
        const src = ctx.createBufferSource();
        src.buffer = buffer;
        const gain = ctx.createGain();
        gain.gain.setValueAtTime(volume, startTime);
        gain.gain.exponentialRampToValueAtTime(0.001, startTime + durationSec);
        src.connect(gain);
        gain.connect(ctx.destination);
        src.start(startTime);
    }

    function playSfx(name) {
        if (muted) return;
        const ctx = ensureAudioCtx();
        if (!ctx) return;
        const t = ctx.currentTime;
        switch (name) {
            case "UI_CLICK":
                scheduleTone(ctx, t, 660, 660, 0.045, "square", 0.14);
                break;
            case "HERO_SLASH":
                scheduleTone(ctx, t, 320, 880, 0.095, "sawtooth", 0.18);
                scheduleTone(ctx, t + 0.095, 1046, 1046, 0.09, "square", 0.15);
                break;
            case "ENEMY_HIT":
                scheduleNoise(ctx, t, 0.08, 0.22);
                scheduleTone(ctx, t + 0.08, 220, 75, 0.16, "square", 0.20);
                break;
            case "LIGHTNING_STRIKE":
                scheduleNoise(ctx, t, 0.14, 0.26);
                scheduleTone(ctx, t + 0.10, 980, 110, 0.22, "sawtooth", 0.20);
                break;
            case "ENEMY_DEFEATED":
                scheduleTone(ctx, t, 523.25, 523.25, 0.09, "square", 0.16);
                scheduleTone(ctx, t + 0.09, 659.25, 659.25, 0.09, "square", 0.16);
                scheduleTone(ctx, t + 0.18, 783.99, 783.99, 0.10, "square", 0.17);
                scheduleTone(ctx, t + 0.28, 1046.5, 1046.5, 0.22, "triangle", 0.20);
                break;
            case "AMBROSIA_HEAL":
                scheduleTone(ctx, t, 440, 440, 0.085, "triangle", 0.16);
                scheduleTone(ctx, t + 0.085, 554.37, 554.37, 0.085, "triangle", 0.16);
                scheduleTone(ctx, t + 0.17, 659.25, 659.25, 0.085, "triangle", 0.17);
                scheduleTone(ctx, t + 0.255, 880, 880, 0.22, "sine", 0.20);
                break;
            case "VICTORY_FANFARE":
                scheduleTone(ctx, t, 523.25, 523.25, 0.11, "square", 0.16);
                scheduleTone(ctx, t + 0.11, 523.25, 523.25, 0.08, "square", 0.14);
                scheduleTone(ctx, t + 0.19, 659.25, 659.25, 0.12, "square", 0.17);
                scheduleTone(ctx, t + 0.31, 783.99, 783.99, 0.15, "square", 0.18);
                scheduleTone(ctx, t + 0.46, 1046.5, 1046.5, 0.32, "triangle", 0.22);
                break;
            case "GAME_OVER":
                scheduleTone(ctx, t, 392.0, 392.0, 0.17, "sawtooth", 0.16);
                scheduleTone(ctx, t + 0.17, 349.23, 349.23, 0.17, "sawtooth", 0.16);
                scheduleTone(ctx, t + 0.34, 311.13, 311.13, 0.19, "sawtooth", 0.16);
                scheduleTone(ctx, t + 0.53, 261.63, 261.63, 0.36, "triangle", 0.18);
                break;
        }
    }

    return {
        isMuted: () => muted,
        setMuted,
        toggleMute,
        playBgm,
        stopBgm,
        playSfx
    };
})();
