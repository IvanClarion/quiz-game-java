package com.olympus.quiz.ui;

import com.olympus.quiz.audio.RetroSoundEngine;
import com.olympus.quiz.data.SaveDataManager;
import com.olympus.quiz.graphics.BackdropRenderer;
import com.olympus.quiz.graphics.PixelSpriteFactory;
import com.olympus.quiz.model.DifficultyLevel;
import com.olympus.quiz.model.EnemyDefinition;
import javafx.animation.AnimationTimer;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.image.WritableImage;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

import java.util.function.Consumer;

/**
 * Animated Indie 2D Greek Mythology Title Screen with live Mount Olympus canvas showcase,
 * quick level selector, saved record bar, and Mythic Bestiary & Rules overlay.
 */
public final class TitleScreenView extends StackPane {

    private final Canvas showcaseCanvas = new Canvas(1080, 220);
    private final BackdropRenderer backdropRenderer = new BackdropRenderer();
    private final AnimationTimer timer;
    private final RetroSoundEngine audio;
    private final SaveDataManager saveManager;
    private final Label recordsLabel = new Label();
    private final Button soundBtn = new Button();
    private final VBox bestiaryModal;
    private final LeaderboardModal leaderboardModal;
    private final VBox nameEntryModal;
    private final TextField nameField = new TextField();
    private final Label nameErrorLabel = new Label();
    private double timeSec = 0;
    private long lastNanos = 0;

    public TitleScreenView(RetroSoundEngine audio,
                           SaveDataManager saveManager,
                           Consumer<String> onStartOdyssey,
                           Consumer<DifficultyLevel> onSelectLevel) {
        this.audio = audio;
        this.saveManager = saveManager;
        getStyleClass().add("screen-container");

        VBox content = new VBox(16);
        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(22, 42, 24, 42));

        // 1. Live Indie 2D Olympus Showcase Banner
        StackPane bannerFrame = new StackPane(showcaseCanvas);
        bannerFrame.getStyleClass().add("banner-frame");
        bannerFrame.setMaxWidth(1078);
        bannerFrame.setPrefWidth(1078);
        bannerFrame.setPrefHeight(222);
        showcaseCanvas.setWidth(1070);
        showcaseCanvas.setHeight(214);
        renderShowcase();

        // 2. Title & Subtitle
        Label title = new Label("OLYMPUS TRIALS");
        title.getStyleClass().add("title-heading");

        Label subtitle = new Label("JAVA ODYSSEY  •  INDIE 2D GREEK MYTHOLOGY QUIZ RPG  •  5.0 HP  •  30 STAGES");
        subtitle.getStyleClass().add("subtitle-text");

        // 3. Primary Play Action (prompts for Warrior Name before starting Full Play)
        Button playBtn = new Button("⚔  BEGIN FULL ODYSSEY  (LEVEL 1 → 3)");
        playBtn.getStyleClass().add("gold-btn");
        playBtn.setOnAction(e -> {
            audio.play(RetroSoundEngine.Sfx.UI_CLICK);
            openFullPlayNamePrompt();
        });

        // 4. Three Difficulty Act Cards (Practice / Trial — unranked, no name required)
        HBox levelCards = new HBox(16);
        levelCards.setAlignment(Pos.CENTER);
        for (DifficultyLevel level : DifficultyLevel.values()) {
            levelCards.getChildren().add(buildLevelCard(level, audio, () -> onSelectLevel.accept(level)));
        }

        // 5. Utility Controls + Save Records
        Button leaderboardBtn = new Button("🏆 LEADERBOARDS");
        leaderboardBtn.getStyleClass().add("secondary-btn");

        Button bestiaryBtn = new Button("📜 MYTHIC BESTIARY & RULES");
        bestiaryBtn.getStyleClass().add("secondary-btn");

        updateSoundLabel(audio);
        soundBtn.getStyleClass().add("secondary-btn");
        soundBtn.setOnAction(e -> {
            audio.toggleMute();
            updateSoundLabel(audio);
        });

        HBox bottomControls = new HBox(14, leaderboardBtn, bestiaryBtn, soundBtn);
        bottomControls.setAlignment(Pos.CENTER);

        recordsLabel.getStyleClass().add("badge-pill");
        refreshRecords(saveManager);

        content.getChildren().addAll(bannerFrame, title, subtitle, playBtn, levelCards, bottomControls, recordsLabel);

        // Modals: Bestiary, Leaderboards, and Full Play Warrior Name Entry
        bestiaryModal = buildBestiaryModal(audio);
        bestiaryModal.setVisible(false);
        bestiaryBtn.setOnAction(e -> {
            audio.play(RetroSoundEngine.Sfx.UI_CLICK);
            bestiaryModal.setVisible(true);
        });

        leaderboardModal = new LeaderboardModal(audio, saveManager);
        leaderboardBtn.setOnAction(e -> {
            audio.play(RetroSoundEngine.Sfx.UI_CLICK);
            leaderboardModal.showModal(-1);
        });

        nameEntryModal = buildNameEntryModal(audio, onStartOdyssey);
        nameEntryModal.setVisible(false);

        getChildren().addAll(content, bestiaryModal, leaderboardModal, nameEntryModal);

        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (lastNanos == 0) {
                    lastNanos = now;
                    return;
                }
                double dt = Math.min(0.05, (now - lastNanos) / 1_000_000_000.0);
                lastNanos = now;
                timeSec += dt;
                renderShowcase();
            }
        };
    }

    public void startAnimation() {
        lastNanos = 0;
        renderShowcase();
        timer.start();
    }

    public void stopAnimation() {
        timer.stop();
    }

    public void refreshRecords(SaveDataManager saveManager) {
        SaveDataManager.SaveData d = saveManager.getData();
        recordsLabel.setText(String.format(
                "BEST SCORE: %d   •   BEST STREAK: %d   •   OLYMPUS VICTORIES: %d",
                d.highScore, d.bestStreak, d.victories
        ));
        updateSoundLabel(audio);
    }

    private void updateSoundLabel(RetroSoundEngine audio) {
        soundBtn.setText(audio.isMuted() ? "🔇 SOUND: OFF" : "🔊 SOUND: ON");
    }

    public void openFullPlayNamePrompt() {
        nameField.setText(saveManager.getLastPlayerName());
        nameErrorLabel.setVisible(false);
        nameErrorLabel.setManaged(false);
        nameEntryModal.setVisible(true);
        Platform.runLater(() -> {
            nameField.requestFocus();
            nameField.selectAll();
        });
    }

    public void openLeaderboardModal() {
        nameEntryModal.setVisible(false);
        leaderboardModal.showModal(-1);
    }

    private VBox buildNameEntryModal(RetroSoundEngine audio, Consumer<String> onStartOdyssey) {
        VBox overlay = new VBox();
        overlay.setAlignment(Pos.CENTER);
        overlay.setStyle("-fx-background-color: rgba(8, 6, 14, 0.86);");
        overlay.setPadding(new Insets(28));

        VBox modal = new VBox(14);
        modal.getStyleClass().add("stone-card-glow");
        modal.setAlignment(Pos.CENTER);
        modal.setMaxWidth(520);
        modal.setPadding(new Insets(28, 34, 26, 34));

        Label badge = new Label("FULL ODYSSEY  •  RANKED MODE");
        badge.getStyleClass().add("badge-pill");

        Label heading = new Label("ENTER WARRIOR NAME");
        heading.getStyleClass().add("section-heading");

        Label hint = new Label("Your name, final score, and highest level reached will be recorded on the Olympus Leaderboards.");
        hint.setWrapText(true);
        hint.setStyle("-fx-font-size: 13px; -fx-text-fill: #D5C9E6; -fx-text-alignment: center;");

        nameField.getStyleClass().add("name-input");
        nameField.setPromptText("e.g., Leonidas, Yoshi, Achilles...");
        nameField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && newVal.length() > SaveDataManager.MAX_NAME_LENGTH) {
                nameField.setText(newVal.substring(0, SaveDataManager.MAX_NAME_LENGTH));
            }
            if (nameErrorLabel.isVisible()) {
                nameErrorLabel.setVisible(false);
                nameErrorLabel.setManaged(false);
            }
        });

        nameErrorLabel.setText("Please enter your warrior name to start Full Play.");
        nameErrorLabel.setStyle("-fx-font-family: Consolas; -fx-font-size: 12px; -fx-text-fill: #FF6B7F;");
        nameErrorLabel.setVisible(false);
        nameErrorLabel.setManaged(false);

        Runnable submit = () -> {
            String cleaned = SaveDataManager.sanitizeName(nameField.getText());
            if (cleaned.isEmpty()) {
                nameErrorLabel.setVisible(true);
                nameErrorLabel.setManaged(true);
                nameField.requestFocus();
                return;
            }
            audio.play(RetroSoundEngine.Sfx.UI_CLICK);
            overlay.setVisible(false);
            onStartOdyssey.accept(cleaned);
        };

        nameField.setOnAction(e -> submit.run());
        overlay.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                overlay.setVisible(false);
            }
        });

        Button startBtn = new Button("⚔  START FULL PLAY");
        startBtn.getStyleClass().add("gold-btn");
        startBtn.setOnAction(e -> submit.run());

        Button cancelBtn = new Button("CANCEL");
        cancelBtn.getStyleClass().add("secondary-btn");
        cancelBtn.setOnAction(e -> {
            audio.play(RetroSoundEngine.Sfx.UI_CLICK);
            overlay.setVisible(false);
        });

        HBox buttons = new HBox(12, cancelBtn, startBtn);
        buttons.setAlignment(Pos.CENTER);

        modal.getChildren().addAll(badge, heading, hint, nameField, nameErrorLabel, buttons);
        overlay.getChildren().add(modal);
        return overlay;
    }

    private VBox buildLevelCard(DifficultyLevel level, RetroSoundEngine audio, Runnable onPick) {
        VBox card = new VBox(6);
        card.getStyleClass().add("stone-card");
        card.setPadding(new Insets(12, 16, 12, 16));
        card.setPrefWidth(346);
        card.setAlignment(Pos.TOP_LEFT);

        Label header = new Label("LEVEL " + level.getLevelNumber() + " • " + level.getDifficultyName());
        header.setStyle("-fx-font-family: Consolas; -fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: "
                + level.getAccentHex() + ";");

        Label tier = new Label(level.getTierTitle() + "  (" + level.getTopicLabel() + ")");
        tier.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #FAF4E6;");

        Label dmg = new Label("Hit: " + level.getDamageFormatted() + " HP   •   Timer: " + level.getTimeLimitLabel() + " / question");
        dmg.setStyle("-fx-font-family: Consolas; -fx-font-size: 11px; -fx-text-fill: #FF8797;");

        StringBuilder foes = new StringBuilder();
        for (EnemyDefinition e : EnemyDefinition.forLevel(level)) {
            if (!foes.isEmpty()) foes.append("\n");
            foes.append("• ").append(e.getStageRangeLabel()).append(": ")
                    .append(e.getDisplayName()).append(" (").append(e.getRankBadge()).append(")");
        }
        Label foeList = new Label(foes.toString());
        foeList.setStyle("-fx-font-family: Consolas; -fx-font-size: 11px; -fx-text-fill: #CEC3DE;");

        Button jumpBtn = new Button("TRIAL / PRACTICE LEVEL " + level.getLevelNumber() + " (UNRANKED)");
        jumpBtn.getStyleClass().add("mini-btn");
        jumpBtn.setMaxWidth(Double.MAX_VALUE);
        jumpBtn.setOnAction(e -> {
            audio.play(RetroSoundEngine.Sfx.UI_CLICK);
            onPick.run();
        });

        card.getChildren().addAll(header, tier, dmg, foeList, jumpBtn);
        return card;
    }

    private VBox buildBestiaryModal(RetroSoundEngine audio) {
        VBox overlay = new VBox();
        overlay.setAlignment(Pos.CENTER);
        overlay.setStyle("-fx-background-color: rgba(8, 6, 14, 0.84);");
        overlay.setPadding(new Insets(28));

        VBox modal = new VBox(14);
        modal.getStyleClass().add("stone-card-glow");
        modal.setMaxWidth(860);
        modal.setMaxHeight(620);
        modal.setPadding(new Insets(22));

        Label heading = new Label("MYTHIC BESTIARY & COMBAT RULES");
        heading.getStyleClass().add("section-heading");

        Label rules = new Label(
                "• You begin with 5.0 Hearts of Health. Every wrong Java answer lets the Greek foe strike you!\n"
                        + "• Level 1 (Easy — Basic Java): -1.0 HP per hit  |  Level 2 (Medium — Intermediate): -1.5 HP  |  Level 3 (Hard — Output Tracing): -2.0 HP.\n"
                        + "• Answer right to strike the foe and advance through Stages 1–10. Defeating Stage 10 restores your full 5.0 HP via Divine Ambrosia!\n"
                        + "• Keyboard Controls: Press 1-4 or A-D to answer (auto-advances after the strike animation; press Space/Enter to skip immediately)."
        );
        rules.setWrapText(true);
        rules.setStyle("-fx-font-size: 13px; -fx-text-fill: #E8DFCE; -fx-line-spacing: 3;");

        VBox roster = new VBox(8);
        for (EnemyDefinition def : EnemyDefinition.values()) {
            HBox row = new HBox(14);
            row.setAlignment(Pos.CENTER_LEFT);
            row.setPadding(new Insets(8, 12, 8, 12));
            row.setStyle("-fx-background-color: #151122; -fx-background-radius: 7; -fx-border-color: #362C4F; -fx-border-radius: 7;");

            Canvas icon = new Canvas(44, 48);
            GraphicsContext gc = icon.getGraphicsContext2D();
            gc.setImageSmoothing(false);
            WritableImage sprite = PixelSpriteFactory.getEnemy(def).idleA();
            gc.drawImage(sprite, 2, 2, 40, 44);

            VBox info = new VBox(2);
            Label name = new Label("L" + def.getLevel().getLevelNumber() + " • " + def.getStageRangeLabel()
                    + " — " + def.getDisplayName() + " (" + def.getRankBadge() + ")");
            name.setStyle("-fx-font-family: Consolas; -fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: " + def.getAuraHex() + ";");
            Label desc = new Label(def.getLore() + "  [Signature: " + def.getAttackName() + ", " + def.getLevel().getDamageFormatted() + " HP]");
            desc.setWrapText(true);
            desc.setStyle("-fx-font-size: 12px; -fx-text-fill: #CFC5DC;");
            info.getChildren().addAll(name, desc);
            HBox.setHgrow(info, Priority.ALWAYS);

            row.getChildren().addAll(icon, info);
            roster.getChildren().add(row);
        }

        ScrollPane scroll = new ScrollPane(roster);
        scroll.setFitToWidth(true);
        VBox.setVgrow(scroll, Priority.ALWAYS);

        Button closeBtn = new Button("CLOSE SCROLL");
        closeBtn.getStyleClass().add("gold-btn");
        closeBtn.setOnAction(e -> {
            audio.play(RetroSoundEngine.Sfx.UI_CLICK);
            overlay.setVisible(false);
        });

        HBox footer = new HBox(closeBtn);
        footer.setAlignment(Pos.CENTER_RIGHT);

        modal.getChildren().addAll(heading, rules, scroll, footer);
        overlay.getChildren().add(modal);
        return overlay;
    }

    private void renderShowcase() {
        double w = showcaseCanvas.getWidth();
        double h = showcaseCanvas.getHeight();
        GraphicsContext gc = showcaseCanvas.getGraphicsContext2D();
        gc.setImageSmoothing(false);

        backdropRenderer.render(gc, EnemyDefinition.BackdropTheme.MOUNT_OLYMPUS, w, h, timeSec);

        boolean tick = ((int) (timeSec * 2.5)) % 2 == 0;
        double groundY = h * 0.77;

        // Draw Hero on left
        WritableImage hero = tick ? PixelSpriteFactory.getHero().idleA() : PixelSpriteFactory.getHero().idleB();
        gc.drawImage(hero, w * 0.16, groundY - 102, 92, 102);

        // Draw the 3 Level Bosses (Odysseus, Perseus, Zeus) menacing on the right!
        EnemyDefinition[] bosses = {EnemyDefinition.ODYSSEUS, EnemyDefinition.PERSEUS, EnemyDefinition.ZEUS};
        double[] xs = {w * 0.52, w * 0.67, w * 0.81};
        for (int i = 0; i < bosses.length; i++) {
            PixelSpriteFactory.SpriteFrames f = PixelSpriteFactory.getEnemy(bosses[i]);
            WritableImage img = tick ? f.idleA() : f.idleB();
            double bob = (i == 2) ? Math.sin(timeSec * 3.0) * 6 - 10 : 0;
            double scale = (i == 2) ? 110 : 94;
            gc.setFill(Color.web(bosses[i].getAuraHex(), 0.22));
            gc.fillOval(xs[i] - 8, groundY - scale + bob + 12, scale + 16, scale * 0.85);
            gc.drawImage(img, xs[i], groundY - scale + bob, scale * 0.92, scale);
        }
    }
}
