package com.olympus.quiz.audio;

import com.olympus.quiz.model.DifficultyLevel;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.SourceDataLine;
import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Audio engine handling:
 * 1) Seamless looping WAV background music for the Main Menu and Levels 1–3
 *    (loaded from com/olympus/quiz/audio/*.wav), and
 * 2) Lightweight procedural 8-bit/16-bit combat SFX via javax.sound.sampled.
 */
public final class RetroSoundEngine {
    private static final float SAMPLE_RATE = 22050f;
    private static final float BGM_GAIN_DB = -6.0f;

    public enum BgmTrack {
        MENU("menu-bg-music.wav"),
        LEVEL_1("level-1-phase.wav"),
        LEVEL_2("level-2-phase.wav"),
        LEVEL_3("level-3-phase.wav");

        private final String fileName;

        BgmTrack(String fileName) {
            this.fileName = fileName;
        }

        public String getFileName() {
            return fileName;
        }

        public static BgmTrack forLevel(DifficultyLevel level) {
            return switch (level) {
                case EASY -> LEVEL_1;
                case MEDIUM -> LEVEL_2;
                case HARD -> LEVEL_3;
            };
        }
    }

    public enum Sfx {
        UI_CLICK,
        HERO_SLASH,
        ENEMY_HIT,
        LIGHTNING_STRIKE,
        ENEMY_DEFEATED,
        AMBROSIA_HEAL,
        VICTORY_FANFARE,
        GAME_OVER
    }

    private final ExecutorService sfxExecutor = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "olympus-retro-sfx");
        t.setDaemon(true);
        return t;
    });

    private final ExecutorService bgmExecutor = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "olympus-bgm-player");
        t.setDaemon(true);
        return t;
    });

    private final Object bgmLock = new Object();
    private Clip activeClip;
    private BgmTrack activeTrack;
    private long pausedMicros = 0L;

    private volatile boolean muted = false;

    public boolean isMuted() {
        return muted;
    }

    public void setMuted(boolean muted) {
        this.muted = muted;
        bgmExecutor.submit(() -> {
            synchronized (bgmLock) {
                if (muted) {
                    if (activeClip != null && activeClip.isRunning()) {
                        pausedMicros = activeClip.getMicrosecondPosition();
                        activeClip.stop();
                    }
                } else {
                    if (activeClip != null) {
                        activeClip.setMicrosecondPosition(pausedMicros % Math.max(1L, activeClip.getMicrosecondLength()));
                        activeClip.loop(Clip.LOOP_CONTINUOUSLY);
                    } else if (activeTrack != null) {
                        startTrackLocked(activeTrack);
                    }
                }
            }
        });
    }

    public boolean toggleMute() {
        boolean nowMuted = !muted;
        setMuted(nowMuted);
        if (!nowMuted) {
            play(Sfx.UI_CLICK);
        }
        return nowMuted;
    }

    /** Starts or seamlessly continues looping the requested WAV BGM track. */
    public void playBgm(BgmTrack track) {
        if (track == null) {
            stopBgm();
            return;
        }
        bgmExecutor.submit(() -> {
            synchronized (bgmLock) {
                if (track == activeTrack) {
                    if (!muted && activeClip != null && !activeClip.isRunning()) {
                        activeClip.loop(Clip.LOOP_CONTINUOUSLY);
                    }
                    return;
                }
                closeClipLocked();
                activeTrack = track;
                pausedMicros = 0L;
                if (!muted) {
                    startTrackLocked(track);
                }
            }
        });
    }

    public void stopBgm() {
        bgmExecutor.submit(() -> {
            synchronized (bgmLock) {
                closeClipLocked();
                activeTrack = null;
                pausedMicros = 0L;
            }
        });
    }

    /** Opens a buffered WAV InputStream from classpath (with dev-folder fallback). */
    public static InputStream openTrackStream(BgmTrack track) throws IOException {
        InputStream cp = RetroSoundEngine.class.getResourceAsStream(track.getFileName());
        if (cp != null) {
            return new BufferedInputStream(cp);
        }
        Path diskFallback = Path.of("src", "main", "java", "com", "olympus", "quiz", "audio", track.getFileName());
        if (Files.exists(diskFallback)) {
            return new BufferedInputStream(Files.newInputStream(diskFallback));
        }
        return null;
    }

    private void startTrackLocked(BgmTrack track) {
        try (InputStream raw = openTrackStream(track)) {
            if (raw == null) {
                return;
            }
            try (AudioInputStream ais = AudioSystem.getAudioInputStream(raw)) {
                Clip clip = AudioSystem.getClip();
                clip.open(ais);
                if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                    FloatControl gain = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
                    float target = Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), BGM_GAIN_DB));
                    gain.setValue(target);
                }
                clip.loop(Clip.LOOP_CONTINUOUSLY);
                activeClip = clip;
            }
        } catch (Exception ignored) {
            // Gracefully ignore missing audio hardware in headless environments
        }
    }

    private void closeClipLocked() {
        if (activeClip != null) {
            try {
                activeClip.stop();
                activeClip.close();
            } catch (Exception ignored) {
            }
            activeClip = null;
        }
    }

    public void play(Sfx sfx) {
        if (muted) {
            return;
        }
        sfxExecutor.submit(() -> {
            try {
                byte[] pcm = switch (sfx) {
                    case UI_CLICK -> tone(660, 45, 0.20, Wave.SQUARE);
                    case HERO_SLASH -> concat(
                            sweep(320, 880, 95, 0.28, Wave.SAWTOOTH),
                            tone(1046, 90, 0.24, Wave.SQUARE)
                    );
                    case ENEMY_HIT -> concat(
                            noise(80, 0.30),
                            sweep(220, 75, 160, 0.32, Wave.SQUARE)
                    );
                    case LIGHTNING_STRIKE -> concat(
                            noise(140, 0.36),
                            sweep(980, 110, 220, 0.30, Wave.SAWTOOTH)
                    );
                    case ENEMY_DEFEATED -> concat(
                            tone(523.25, 90, 0.25, Wave.SQUARE),
                            tone(659.25, 90, 0.25, Wave.SQUARE),
                            tone(783.99, 100, 0.26, Wave.SQUARE),
                            tone(1046.50, 210, 0.28, Wave.TRIANGLE)
                    );
                    case AMBROSIA_HEAL -> concat(
                            tone(440.0, 85, 0.22, Wave.TRIANGLE),
                            tone(554.37, 85, 0.22, Wave.TRIANGLE),
                            tone(659.25, 85, 0.24, Wave.TRIANGLE),
                            tone(880.0, 220, 0.26, Wave.SINE)
                    );
                    case VICTORY_FANFARE -> concat(
                            tone(523.25, 110, 0.25, Wave.SQUARE),
                            tone(523.25, 80, 0.22, Wave.SQUARE),
                            tone(659.25, 120, 0.26, Wave.SQUARE),
                            tone(783.99, 150, 0.27, Wave.SQUARE),
                            tone(1046.50, 320, 0.30, Wave.TRIANGLE)
                    );
                    case GAME_OVER -> concat(
                            tone(392.0, 170, 0.24, Wave.SAWTOOTH),
                            tone(349.23, 170, 0.24, Wave.SAWTOOTH),
                            tone(311.13, 190, 0.24, Wave.SAWTOOTH),
                            tone(261.63, 360, 0.26, Wave.TRIANGLE)
                    );
                };
                playPcm(pcm);
            } catch (Exception ignored) {
                // Gracefully ignore missing sound device in headless/CI environments
            }
        });
    }

    public void shutdown() {
        synchronized (bgmLock) {
            closeClipLocked();
            activeTrack = null;
        }
        bgmExecutor.shutdownNow();
        sfxExecutor.shutdownNow();
    }

    private enum Wave { SINE, SQUARE, TRIANGLE, SAWTOOTH }

    private void playPcm(byte[] pcm) throws Exception {
        AudioFormat format = new AudioFormat(SAMPLE_RATE, 16, 1, true, false);
        try (SourceDataLine line = AudioSystem.getSourceDataLine(format)) {
            line.open(format);
            line.start();
            line.write(pcm, 0, pcm.length);
            line.drain();
        }
    }

    private byte[] tone(double freqHz, int durationMs, double volume, Wave wave) {
        return sweep(freqHz, freqHz, durationMs, volume, wave);
    }

    private byte[] sweep(double startFreq, double endFreq, int durationMs, double volume, Wave wave) {
        int samples = (int) ((durationMs / 1000.0) * SAMPLE_RATE);
        byte[] buf = new byte[samples * 2];
        double phase = 0.0;
        for (int i = 0; i < samples; i++) {
            double t = (double) i / samples;
            double freq = startFreq + (endFreq - startFreq) * t;
            phase += (2.0 * Math.PI * freq) / SAMPLE_RATE;

            double raw = switch (wave) {
                case SINE -> Math.sin(phase);
                case SQUARE -> Math.sin(phase) >= 0 ? 1.0 : -1.0;
                case TRIANGLE -> (2.0 / Math.PI) * Math.asin(Math.sin(phase));
                case SAWTOOTH -> 2.0 * ((phase / (2.0 * Math.PI)) % 1.0) - 1.0;
            };

            double env = Math.min(1.0, i / 120.0) * (1.0 - 0.85 * t);
            short sample = (short) (raw * env * volume * Short.MAX_VALUE);
            buf[i * 2] = (byte) (sample & 0xFF);
            buf[i * 2 + 1] = (byte) ((sample >> 8) & 0xFF);
        }
        return buf;
    }

    private byte[] noise(int durationMs, double volume) {
        int samples = (int) ((durationMs / 1000.0) * SAMPLE_RATE);
        byte[] buf = new byte[samples * 2];
        long seed = 0x5DEECE66DL;
        for (int i = 0; i < samples; i++) {
            seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
            double raw = ((seed / (double) 0x7fffffffL) * 2.0) - 1.0;
            double env = 1.0 - ((double) i / samples);
            short sample = (short) (raw * env * volume * Short.MAX_VALUE);
            buf[i * 2] = (byte) (sample & 0xFF);
            buf[i * 2 + 1] = (byte) ((sample >> 8) & 0xFF);
        }
        return buf;
    }

    private byte[] concat(byte[]... parts) {
        int total = 0;
        for (byte[] p : parts) total += p.length;
        byte[] out = new byte[total];
        int offset = 0;
        for (byte[] p : parts) {
            System.arraycopy(p, 0, out, offset, p.length);
            offset += p.length;
        }
        return out;
    }
}
