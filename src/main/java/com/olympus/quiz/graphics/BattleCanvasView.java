package com.olympus.quiz.graphics;

import com.olympus.quiz.model.AnswerResult;
import com.olympus.quiz.model.DifficultyLevel;
import com.olympus.quiz.model.EnemyDefinition;
import com.olympus.quiz.model.GameState;
import javafx.animation.AnimationTimer;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

/**
 * Hardware-accelerated 60 FPS indie 2D battle arena Canvas with pixel-art sprites,
 * signature Greek god/warrior attack VFX, screen shake, particle bursts, and half-heart HUD.
 */
public final class BattleCanvasView extends Pane {

    private final Canvas canvas = new Canvas(1240, 310);
    private final BackdropRenderer backdropRenderer = new BackdropRenderer();
    private final ParticleSystem particles = new ParticleSystem();

    private DifficultyLevel displayLevel = DifficultyLevel.EASY;
    private EnemyDefinition displayEnemy = EnemyDefinition.TROJAN_WARRIOR;
    private int displayStage = 1;
    private int displayHalfHearts = GameState.MAX_HALF_HEARTS;
    private int displayScore = 0;
    private int displayStreak = 0;
    private int displayEnemyRemainingHp = 3;
    private String displayPlayerName = "JAVA HOPLITE";

    // Animation state
    private double timeSec = 0;
    private double emberAccum = 0;
    private double shakeTimer = 0;
    private double shakeMagnitude = 0;

    private double heroLunge = 0;
    private double enemyLunge = 0;
    private double heroHurtFlash = 0;
    private double enemyHurtFlash = 0;
    private double enemyFadeAlpha = 1.0;

    // Active attack VFX overlay
    private boolean heroSlashActive = false;
    private double heroSlashProgress = 0;

    private EnemyDefinition.AttackVfx activeEnemyVfx = null;
    private double enemyVfxProgress = 0;

    private AnimationTimer timer;
    private long lastNanos = 0;

    public BattleCanvasView() {
        setMinHeight(270);
        setPrefHeight(315);
        setMaxHeight(345);
        getChildren().add(canvas);

        canvas.widthProperty().bind(widthProperty());
        canvas.heightProperty().bind(heightProperty());

        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (lastNanos == 0) {
                    lastNanos = now;
                    return;
                }
                double dt = Math.min(0.05, (now - lastNanos) / 1_000_000_000.0);
                lastNanos = now;
                update(dt);
                render();
            }
        };
    }

    public void startLoop() {
        lastNanos = 0;
        timer.start();
    }

    public void stopLoop() {
        timer.stop();
    }

    public void syncFromState(GameState state) {
        this.displayLevel = state.getCurrentLevel();
        this.displayStage = state.getCurrentStage();
        this.displayEnemy = state.getCurrentEnemy();
        this.displayHalfHearts = state.getPlayerHalfHearts();
        this.displayScore = state.getScore();
        this.displayStreak = state.getStreak();
        this.displayEnemyRemainingHp = displayEnemy.getRemainingPhaseHp(displayStage);
        this.displayPlayerName = state.isPracticeMode()
                ? "PRACTICE"
                : state.getPlayerName().toUpperCase();
        this.enemyFadeAlpha = 1.0;
    }

    public void triggerHeroStrike(AnswerResult result) {
        double w = Math.max(800, canvas.getWidth());
        double h = Math.max(280, canvas.getHeight());
        double enemyX = w * 0.72;
        double enemyY = h * 0.56;

        this.displayScore += result.pointsEarned();
        this.displayStreak = result.currentStreak();
        this.displayEnemyRemainingHp = result.enemyDefeated()
                ? 0
                : Math.max(0, displayEnemyRemainingHp - 1);

        heroLunge = 1.0;
        heroSlashActive = true;
        heroSlashProgress = 0.0;
        enemyHurtFlash = 0.28;
        shakeTimer = 0.20;
        shakeMagnitude = result.enemyDefeated() ? 10 : 5;

        particles.burst(enemyX, enemyY, Color.web("#66F0FF"), Color.web("#FFE066"),
                result.enemyDefeated() ? 42 : 22, 220, 140);

        String callout = result.enemyDefeated()
                ? result.enemyBefore().getDisplayName().toUpperCase() + " VANQUISHED!"
                : "STRIKE! +" + result.pointsEarned();
        particles.addFloatingText(enemyX, enemyY - 48, callout,
                result.enemyDefeated() ? Color.web("#FFE066") : Color.web("#7CF5FF"),
                result.enemyDefeated() ? 20 : 18);

        if (result.enemyDefeated()) {
            enemyFadeAlpha = 0.15;
        }
    }

    public void triggerEnemyStrike(AnswerResult result) {
        double w = Math.max(800, canvas.getWidth());
        double h = Math.max(280, canvas.getHeight());
        double heroX = w * 0.27;
        double heroY = h * 0.56;

        this.displayHalfHearts = result.playerHalfHeartsAfter();
        this.displayStreak = 0;

        enemyLunge = 1.0;
        activeEnemyVfx = result.enemyBefore().getAttackVfx();
        enemyVfxProgress = 0.0;
        heroHurtFlash = 0.34;
        shakeTimer = 0.32;
        shakeMagnitude = 5 + result.damageTakenHalfHearts() * 2.5;

        Color aura = Color.web(result.enemyBefore().getAuraHex());
        particles.burst(heroX, heroY, Color.web("#FF445E"), aura, 30, 230, 190);
        particles.addFloatingText(heroX, heroY - 52,
                result.damageTakenFormatted() + " HP!",
                Color.web("#FF576E"), 22);
    }

    public void clearEffects() {
        particles.clear();
        heroSlashActive = false;
        activeEnemyVfx = null;
        enemyFadeAlpha = 1.0;
        shakeTimer = 0;
    }

    private void update(double dt) {
        timeSec += dt;
        emberAccum += dt;
        if (emberAccum >= 0.12 && canvas.getWidth() > 0) {
            emberAccum = 0;
            particles.spawnAmbientEmber(canvas.getWidth(), canvas.getHeight(),
                    backdropRenderer.ambientEmberColor(displayEnemy.getBackdropTheme()));
        }

        if (shakeTimer > 0) shakeTimer = Math.max(0, shakeTimer - dt);
        if (heroLunge > 0) heroLunge = Math.max(0, heroLunge - dt * 3.2);
        if (enemyLunge > 0) enemyLunge = Math.max(0, enemyLunge - dt * 3.0);
        if (heroHurtFlash > 0) heroHurtFlash = Math.max(0, heroHurtFlash - dt);
        if (enemyHurtFlash > 0) enemyHurtFlash = Math.max(0, enemyHurtFlash - dt);

        if (heroSlashActive) {
            heroSlashProgress += dt * 3.4;
            if (heroSlashProgress >= 1.0) heroSlashActive = false;
        }
        if (activeEnemyVfx != null) {
            enemyVfxProgress += dt * 2.6;
            if (enemyVfxProgress >= 1.0) activeEnemyVfx = null;
        }

        particles.update(dt);
    }

    private void render() {
        double w = canvas.getWidth();
        double h = canvas.getHeight();
        if (w <= 10 || h <= 10) return;

        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.clearRect(0, 0, w, h);
        gc.setImageSmoothing(false); // Crisp retro pixel art!
        gc.save();

        if (shakeTimer > 0) {
            double dx = (Math.sin(timeSec * 85) * shakeMagnitude) * (shakeTimer / 0.32);
            double dy = (Math.cos(timeSec * 97) * shakeMagnitude * 0.6) * (shakeTimer / 0.32);
            gc.translate(dx, dy);
        }

        // 1. Greek Mythology Parallax Backdrop
        backdropRenderer.render(gc, displayEnemy.getBackdropTheme(), w, h, timeSec);

        double groundY = h * 0.77;
        boolean frameTick = ((int) (timeSec * 2.4)) % 2 == 0;

        // 2. Hero Sprite (Left side)
        double heroBaseX = w * 0.26;
        double heroX = heroBaseX + Math.sin(heroLunge * Math.PI) * (w * 0.20) - (heroHurtFlash > 0 ? 12 : 0);
        double heroScale = Math.max(4.5, Math.min(6.2, h / 52.0));
        PixelSpriteFactory.SpriteFrames heroFrames = PixelSpriteFactory.getHero();
        WritableImage heroImg = heroHurtFlash > 0.10 ? heroFrames.flash()
                : (frameTick ? heroFrames.idleA() : heroFrames.idleB());
        double heroW = heroImg.getWidth() * heroScale;
        double heroH = heroImg.getHeight() * heroScale;
        double heroY = groundY - heroH + 6;

        // Ground shadow
        gc.setFill(Color.rgb(8, 6, 14, 0.48));
        gc.fillOval(heroX - heroW * 0.38, groundY - 8, heroW * 0.76, 16);
        gc.drawImage(heroImg, Math.round(heroX - heroW / 2), Math.round(heroY), heroW, heroH);

        // 3. Greek Enemy Sprite (Right side)
        double enemyBaseX = w * 0.73;
        double enemyX = enemyBaseX - Math.sin(enemyLunge * Math.PI) * (w * 0.18) + (enemyHurtFlash > 0 ? 14 : 0);
        double bossBonus = displayEnemy.isBoss() ? 1.15 : 1.0;
        double enemyScale = Math.max(4.6, Math.min(6.5, h / 50.0)) * bossBonus;
        PixelSpriteFactory.SpriteFrames enemyFrames = PixelSpriteFactory.getEnemy(displayEnemy);
        WritableImage enemyImg = enemyHurtFlash > 0.10 ? enemyFrames.flash()
                : (frameTick ? enemyFrames.idleA() : enemyFrames.idleB());
        double enemyW = enemyImg.getWidth() * enemyScale;
        double enemyH = enemyImg.getHeight() * enemyScale;
        // Full Gods float slightly above the dais!
        double floatOffset = (displayLevel == DifficultyLevel.HARD) ? Math.sin(timeSec * 3.2) * 7 - 8 : 0;
        double enemyY = groundY - enemyH + 6 + floatOffset;

        // Enemy divine aura glow
        gc.setFill(Color.web(displayEnemy.getAuraHex(), 0.16 + 0.06 * Math.sin(timeSec * 3.0)));
        gc.fillOval(enemyX - enemyW * 0.55, enemyY + enemyH * 0.12, enemyW * 1.1, enemyH * 0.88);
        gc.setFill(Color.rgb(8, 6, 14, 0.50));
        gc.fillOval(enemyX - enemyW * 0.40, groundY - 8, enemyW * 0.80, 16);

        gc.setGlobalAlpha(enemyFadeAlpha);
        gc.drawImage(enemyImg, Math.round(enemyX - enemyW / 2), Math.round(enemyY), enemyW, enemyH);
        gc.setGlobalAlpha(1.0);

        // 4. Active Combat VFX
        if (heroSlashActive) {
            drawHeroSlashVfx(gc, enemyX, enemyY + enemyH * 0.45, heroSlashProgress);
        }
        if (activeEnemyVfx != null) {
            drawEnemyAttackVfx(gc, activeEnemyVfx, enemyX, enemyY + enemyH * 0.42,
                    heroX, heroY + heroH * 0.45, enemyVfxProgress);
        }

        // 5. Particles & Floating Combat Callouts
        particles.render(gc);

        gc.restore();

        // 6. Indie Battle HUD Overlay (never shakes excessively; stays razor-sharp)
        renderHud(gc, w, h);
    }

    private void drawHeroSlashVfx(GraphicsContext gc, double cx, double cy, double p) {
        double alpha = 1.0 - p;
        gc.save();
        gc.setGlobalAlpha(alpha);
        gc.setStroke(Color.web("#7CF5FF"));
        gc.setLineWidth(8 * (1.0 - p * 0.5));
        gc.strokeArc(cx - 58, cy - 58, 116, 116, 40 - p * 25, 115, javafx.scene.shape.ArcType.OPEN);
        gc.setStroke(Color.web("#FFF6B3"));
        gc.setLineWidth(3);
        gc.strokeArc(cx - 48, cy - 48, 96, 96, 48 - p * 25, 100, javafx.scene.shape.ArcType.OPEN);
        gc.restore();
    }

    private void drawEnemyAttackVfx(GraphicsContext gc, EnemyDefinition.AttackVfx vfx,
                                    double sx, double sy, double tx, double ty, double p) {
        gc.save();
        double alpha = Math.max(0, 1.0 - p * 0.85);
        gc.setGlobalAlpha(alpha);
        double curX = sx + (tx - sx) * Math.min(1.0, p * 1.4);
        double curY = sy + (ty - sy) * Math.min(1.0, p * 1.4);

        switch (vfx) {
            case LIGHTNING_STRIKE -> {
                if (p < 0.25) {
                    gc.setFill(Color.web("#FFF9C4", 0.28 * (1.0 - p * 4)));
                    gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
                }
                gc.setStroke(Color.web("#FFE652"));
                gc.setLineWidth(7);
                drawBoltSegment(gc, tx, 0, tx, ty + 32);
                gc.setStroke(Color.web("#FFFFFF"));
                gc.setLineWidth(2.5);
                drawBoltSegment(gc, tx, 0, tx, ty + 32);
            }
            case ARROW_VOLLEY -> {
                gc.setStroke(Color.web("#FFD966"));
                gc.setLineWidth(4);
                for (int i = -1; i <= 1; i++) {
                    double ox = curX + i * 24;
                    double oy = curY + i * 16;
                    gc.strokeLine(ox + 34, oy - 6, ox - 16, oy + 4);
                }
            }
            case GORGON_BEAM, WISDOM_LANCE -> {
                Color beam = (vfx == EnemyDefinition.AttackVfx.GORGON_BEAM)
                        ? Color.web("#3CE09B") : Color.web("#66D9FF");
                gc.setStroke(beam);
                gc.setLineWidth(14 * (1.0 - p * 0.6));
                gc.strokeLine(sx - 20, sy, tx, ty);
                gc.setStroke(Color.WHITE);
                gc.setLineWidth(4);
                gc.strokeLine(sx - 20, sy, tx, ty);
            }
            case CLUB_SHOCKWAVE -> {
                double radius = 24 + p * 95;
                gc.setStroke(Color.web("#E3B464"));
                gc.setLineWidth(6 * (1.0 - p));
                gc.strokeOval(tx - radius, ty + 24 - radius * 0.28, radius * 2, radius * 0.56);
            }
            case RETRIBUTION_SLASH -> {
                gc.setStroke(Color.web("#C77DFF"));
                gc.setLineWidth(7);
                gc.strokeLine(tx - 44, ty - 44, tx + 44, ty + 44);
                gc.strokeLine(tx + 44, ty - 44, tx - 44, ty + 44);
            }
            default -> {
                // SPEAR_LUNGE, HEAVY_CLEAVE, GOLDEN_THRUST
                Color slash = (vfx == EnemyDefinition.AttackVfx.GOLDEN_THRUST)
                        ? Color.web("#FFE066") : Color.web("#FF5E5E");
                gc.setStroke(slash);
                gc.setLineWidth(8 * (1.0 - p * 0.4));
                gc.strokeLine(tx + 52, ty - 34, tx - 42, ty + 34);
                gc.setStroke(Color.WHITE);
                gc.setLineWidth(2.5);
                gc.strokeLine(tx + 44, ty - 28, tx - 36, ty + 28);
            }
        }
        gc.restore();
    }

    private void drawBoltSegment(GraphicsContext gc, double x1, double y1, double x2, double y2) {
        int segs = 7;
        double cx = x1, cy = y1;
        for (int i = 1; i <= segs; i++) {
            double t = (double) i / segs;
            double nx = x1 + (x2 - x1) * t + (i < segs ? ((i % 2 == 0 ? 22 : -22)) : 0);
            double ny = y1 + (y2 - y1) * t;
            gc.strokeLine(cx, cy, nx, ny);
            cx = nx;
            cy = ny;
        }
    }

    private void renderHud(GraphicsContext gc, double w, double h) {
        // Top-Left: Player 5-Heart Panel (supports half-hearts cleanly)
        double leftBoxW = 264;
        gc.setFill(Color.rgb(14, 12, 22, 0.80));
        gc.fillRoundRect(16, 12, leftBoxW, 66, 10, 10);
        gc.setStroke(Color.web("#C99A49", 0.72));
        gc.setLineWidth(1.5);
        gc.strokeRoundRect(16, 12, leftBoxW, 66, 10, 10);

        gc.setTextAlign(TextAlignment.LEFT);
        gc.setFont(Font.font("Consolas", FontWeight.BOLD, 12));
        gc.setFill(Color.web("#F0D9A8"));
        String labelName = displayPlayerName.length() > 14 ? displayPlayerName.substring(0, 14) : displayPlayerName;
        String hpText = String.format("%s   HP %.1f / 5.0", labelName, displayHalfHearts / 2.0);
        gc.fillText(hpText, 28, 30);

        double heartSize = 26;
        for (int i = 0; i < 5; i++) {
            int rem = displayHalfHearts - (i * 2);
            WritableImage heartImg = rem >= 2 ? PixelSpriteFactory.getFullHeart()
                    : (rem == 1 ? PixelSpriteFactory.getHalfHeart() : PixelSpriteFactory.getEmptyHeart());
            gc.drawImage(heartImg, 28 + i * 32, 39, heartSize, heartSize * (12.0 / 13.0));
        }

        // Top-Center: Level, Stage & Score Pill
        double midW = 330;
        double midX = (w - midW) / 2.0;
        gc.setFill(Color.rgb(14, 12, 22, 0.82));
        gc.fillRoundRect(midX, 12, midW, 56, 10, 10);
        gc.setStroke(Color.web(displayLevel.getAccentHex(), 0.85));
        gc.strokeRoundRect(midX, 12, midW, 56, 10, 10);

        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Font.font("Consolas", FontWeight.BOLD, 13));
        gc.setFill(Color.web(displayLevel.getAccentHex()));
        gc.fillText("LEVEL " + displayLevel.getLevelNumber() + " • " + displayLevel.getTierTitle().toUpperCase(),
                w / 2.0, 32);

        gc.setFont(Font.font("Consolas", FontWeight.BOLD, 12));
        gc.setFill(Color.web("#EAE4D3"));
        String streakPart = displayStreak >= 2 ? "  •  STREAK x" + displayStreak : "";
        gc.fillText("STAGE " + displayStage + " / 10   •   SCORE " + displayScore + streakPart, w / 2.0, 52);

        // Top-Right: Enemy Nameplate, Damage Threat & Phase HP Pips
        double rightW = 285;
        double rightX = w - rightW - 16;
        gc.setFill(Color.rgb(14, 12, 22, 0.80));
        gc.fillRoundRect(rightX, 12, rightW, 66, 10, 10);
        gc.setStroke(Color.web(displayEnemy.getAuraHex(), 0.82));
        gc.strokeRoundRect(rightX, 12, rightW, 66, 10, 10);

        gc.setTextAlign(TextAlignment.RIGHT);
        gc.setFont(Font.font("Consolas", FontWeight.BOLD, 14));
        gc.setFill(Color.web("#FFF2D6"));
        gc.fillText(displayEnemy.getDisplayName().toUpperCase(), rightX + rightW - 14, 31);

        gc.setFont(Font.font("Consolas", FontWeight.BOLD, 11));
        gc.setFill(Color.web("#FF7885"));
        gc.fillText(displayEnemy.getRankBadge() + "  •  HIT " + displayLevel.getDamageFormatted() + " HP",
                rightX + rightW - 14, 48);

        // Enemy Phase HP Pips (3 for 1-3 & 4-6; 4 for 7-10 Boss)
        int maxPips = displayEnemy.getMaxPhaseHp();
        double pipW = 36;
        double gap = 6;
        double totalPipW = maxPips * pipW + (maxPips - 1) * gap;
        double pipStartX = rightX + rightW - 14 - totalPipW;
        for (int i = 0; i < maxPips; i++) {
            boolean filled = i < displayEnemyRemainingHp;
            gc.setFill(filled ? Color.web(displayEnemy.getAuraHex()) : Color.web("#2B2438"));
            gc.fillRoundRect(pipStartX + i * (pipW + gap), 56, pipW, 12, 4, 4);
            gc.setStroke(Color.web("#110D18"));
            gc.setLineWidth(1);
            gc.strokeRoundRect(pipStartX + i * (pipW + gap), 56, pipW, 12, 4, 4);
        }
    }
}
