package com.olympus.quiz.ui;

import com.olympus.quiz.audio.RetroSoundEngine;
import com.olympus.quiz.graphics.PixelSpriteFactory;
import com.olympus.quiz.model.DifficultyLevel;
import com.olympus.quiz.model.GameState;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * Celebratory Ambrosia Health Restoration screen shown after clearing Stage 10
 * of Level 1 or Level 2 before advancing to the next tier.
 */
public final class LevelCompleteView extends VBox {

    private final RetroSoundEngine audio;
    private final Label badgeLabel = new Label("LEVEL PHASE CLEARED");
    private final Label titleLabel = new Label();
    private final Label healBanner = new Label("✨ DIVINE AMBROSIA GRANTED — HEALTH FULLY RESTORED TO 5.0 / 5.0 HP! ✨");
    private final Canvas heartsCanvas = new Canvas(240, 44);
    private final Label statsLabel = new Label();
    private final Label nextPreviewLabel = new Label();
    private final Button proceedBtn = new Button();

    private Runnable onProceed;

    public LevelCompleteView(RetroSoundEngine audio) {
        this.audio = audio;
        getStyleClass().add("screen-container");
        setAlignment(Pos.CENTER);
        setSpacing(18);
        setPadding(new Insets(36));

        VBox card = new VBox(16);
        card.getStyleClass().add("stone-card-glow");
        card.setAlignment(Pos.CENTER);
        card.setMaxWidth(760);
        card.setPadding(new Insets(32, 42, 32, 42));

        badgeLabel.getStyleClass().add("badge-pill");
        titleLabel.getStyleClass().add("title-heading");
        titleLabel.setStyle("-fx-font-size: 34px;");

        healBanner.setStyle("-fx-font-family: Consolas; -fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #64F5B8;");

        drawFiveFullHearts();

        statsLabel.setWrapText(true);
        statsLabel.setWrapText(true);
        statsLabel.setStyle("-fx-font-family: Consolas; -fx-font-size: 13px; -fx-text-fill: #EFE5D1; -fx-text-alignment: center;");
        nextPreviewLabel.setWrapText(true);
        nextPreviewLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #D5C9E6; -fx-text-alignment: center;");

        proceedBtn.getStyleClass().add("gold-btn");
        proceedBtn.setOnAction(e -> triggerProceed());

        HBox heroPreview = new HBox(18);
        heroPreview.setAlignment(Pos.CENTER);
        Canvas heroCanvas = new Canvas(76, 84);
        GraphicsContext hgc = heroCanvas.getGraphicsContext2D();
        hgc.setImageSmoothing(false);
        hgc.drawImage(PixelSpriteFactory.getHero().idleA(), 4, 4, 68, 76);
        heroPreview.getChildren().addAll(heroCanvas, heartsCanvas);

        card.getChildren().addAll(badgeLabel, titleLabel, heroPreview, healBanner, statsLabel, nextPreviewLabel, proceedBtn);
        getChildren().add(card);
    }

    public void configure(GameState state, Runnable onProceed) {
        this.onProceed = onProceed;
        DifficultyLevel cleared = state.getCurrentLevel();
        DifficultyLevel upcoming = cleared.next().orElseThrow();

        badgeLabel.setText(cleared.getActTitle() + "  •  COMPLETE");
        titleLabel.setText("LEVEL " + cleared.getLevelNumber() + " CONQUERED!");

        statsLabel.setText(String.format(
                "Level Accuracy: %.0f%% (%d/%d)   •   Damage Taken: %.1f HP   •   Total Score: %d   •   Best Streak: %d",
                state.getLevelAccuracyPercent(),
                state.getLevelCorrect(),
                state.getLevelAnswered(),
                state.getLevelDamageTakenHearts(),
                state.getScore(),
                state.getBestStreak()
        ));

        nextPreviewLabel.setText(String.format(
                "Prepare for Level %d — %s (%s)!\nJava Challenge: %s  •  Enemy Hit Penalty increases to %s HP.",
                upcoming.getLevelNumber(),
                upcoming.getTierTitle(),
                upcoming.getDifficultyName(),
                upcoming.getTopicLabel(),
                upcoming.getDamageFormatted()
        ));

        proceedBtn.setText("⚔  MARCH TO LEVEL " + upcoming.getLevelNumber() + ": "
                + upcoming.getTierTitle().toUpperCase() + "  [ENTER]");

        audio.play(RetroSoundEngine.Sfx.AMBROSIA_HEAL);
    }

    public void triggerProceed() {
        audio.play(RetroSoundEngine.Sfx.UI_CLICK);
        if (onProceed != null) {
            onProceed.run();
        }
    }

    private void drawFiveFullHearts() {
        GraphicsContext gc = heartsCanvas.getGraphicsContext2D();
        gc.setImageSmoothing(false);
        WritableImage full = PixelSpriteFactory.getFullHeart();
        for (int i = 0; i < 5; i++) {
            gc.drawImage(full, 12 + i * 44, 6, 34, 32);
        }
    }
}
