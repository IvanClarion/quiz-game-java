package com.olympus.quiz.ui;

import com.olympus.quiz.audio.RetroSoundEngine;
import com.olympus.quiz.data.SaveDataManager;
import com.olympus.quiz.graphics.PixelSpriteFactory;
import com.olympus.quiz.model.EnemyDefinition;
import com.olympus.quiz.model.GameState;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * Grand Victory (Champion of Olympus) and Game Over (Fallen in Hades) screen,
 * showing Full Play leaderboard rank (or Practice/Trial unranked status).
 */
public final class EndScreenView extends StackPane {

    private final RetroSoundEngine audio;
    private final Label badgeLabel = new Label();
    private final Label headingLabel = new Label();
    private final Label subLabel = new Label();
    private final Canvas emblemCanvas = new Canvas(130, 130);
    private final Label rankLabel = new Label();
    private final Label leaderboardStatusLabel = new Label();
    private final Label statsLabel = new Label();

    private final Button retryLevelBtn = new Button();
    private final Button restartFullBtn = new Button("⚔  NEW FULL ODYSSEY");
    private final Button leaderboardBtn = new Button("🏆 LEADERBOARDS");
    private final Button titleBtn = new Button("⌂  TITLE SCREEN");
    private final LeaderboardModal leaderboardModal;

    private Runnable onRetryLevel;
    private Runnable onRestartFull;
    private Runnable onTitle;
    private int lastRecordedRank = -1;

    public EndScreenView(RetroSoundEngine audio, SaveDataManager saveManager) {
        this.audio = audio;
        this.leaderboardModal = new LeaderboardModal(audio, saveManager);
        getStyleClass().add("screen-container");

        VBox content = new VBox();
        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(36));

        VBox card = new VBox(14);
        card.getStyleClass().add("stone-card-glow");
        card.setAlignment(Pos.CENTER);
        card.setMaxWidth(800);
        card.setPadding(new Insets(30, 40, 30, 40));

        badgeLabel.getStyleClass().add("badge-pill");
        headingLabel.getStyleClass().add("title-heading");
        subLabel.setWrapText(true);
        subLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #E3D9ED; -fx-text-alignment: center;");

        rankLabel.setStyle("-fx-font-family: Consolas; -fx-font-weight: bold; -fx-font-size: 17px; -fx-text-fill: #FFE18A;");
        leaderboardStatusLabel.getStyleClass().add("badge-pill");
        statsLabel.setWrapText(true);
        statsLabel.setStyle("-fx-font-family: Consolas; -fx-font-size: 13px; -fx-text-fill: #D5CCE2; -fx-text-alignment: center;");

        retryLevelBtn.getStyleClass().add("gold-btn");
        retryLevelBtn.setOnAction(e -> {
            audio.play(RetroSoundEngine.Sfx.UI_CLICK);
            if (onRetryLevel != null) onRetryLevel.run();
        });

        restartFullBtn.getStyleClass().add("secondary-btn");
        restartFullBtn.setOnAction(e -> {
            audio.play(RetroSoundEngine.Sfx.UI_CLICK);
            if (onRestartFull != null) onRestartFull.run();
        });

        leaderboardBtn.getStyleClass().add("secondary-btn");
        leaderboardBtn.setOnAction(e -> {
            audio.play(RetroSoundEngine.Sfx.UI_CLICK);
            leaderboardModal.showModal(lastRecordedRank);
        });

        titleBtn.getStyleClass().add("secondary-btn");
        titleBtn.setOnAction(e -> {
            audio.play(RetroSoundEngine.Sfx.UI_CLICK);
            if (onTitle != null) onTitle.run();
        });

        HBox buttons = new HBox(12, retryLevelBtn, restartFullBtn, leaderboardBtn, titleBtn);
        buttons.setAlignment(Pos.CENTER);

        card.getChildren().addAll(
                badgeLabel, headingLabel, emblemCanvas, subLabel,
                rankLabel, leaderboardStatusLabel, statsLabel, buttons
        );
        content.getChildren().add(card);
        getChildren().addAll(content, leaderboardModal);
    }

    public void configure(GameState state,
                          int recordedLeaderboardRank,
                          Runnable onRetryLevel,
                          Runnable onRestartFull,
                          Runnable onTitle) {
        this.onRetryLevel = onRetryLevel;
        this.onRestartFull = onRestartFull;
        this.onTitle = onTitle;
        this.lastRecordedRank = recordedLeaderboardRank;
        leaderboardModal.setVisible(false);

        GraphicsContext gc = emblemCanvas.getGraphicsContext2D();
        gc.clearRect(0, 0, emblemCanvas.getWidth(), emblemCanvas.getHeight());
        gc.setImageSmoothing(false);

        if (state.isVictory()) {
            badgeLabel.setText("ALL 30 STAGES CONQUERED  •  ZEUS DEFEATED");
            headingLabel.setText("CHAMPION OF OLYMPUS!");
            subLabel.setText("You mastered Basic Java, Intermediate OOP, and Full-God Output Tracing to claim Mount Olympus!");
            gc.drawImage(PixelSpriteFactory.getHero().idleA(), 16, 10, 98, 110);

            retryLevelBtn.setVisible(false);
            retryLevelBtn.setManaged(false);
            restartFullBtn.getStyleClass().setAll("gold-btn");
            audio.play(RetroSoundEngine.Sfx.VICTORY_FANFARE);
        } else {
            EnemyDefinition killer = state.getCurrentEnemy();
            badgeLabel.setText("DEFEATED ON LEVEL " + state.getCurrentLevel().getLevelNumber()
                    + "  •  STAGE " + state.getCurrentStage() + " / 10");
            headingLabel.setText("FALLEN IN BATTLE");
            subLabel.setText(killer.getDisplayName() + " (" + killer.getRankBadge() + ") overwhelmed your defenses with "
                    + killer.getAttackName() + " (" + state.getCurrentLevel().getDamageFormatted() + " HP). Rise again with full 5.0 HP!");
            gc.drawImage(PixelSpriteFactory.getEnemy(killer).idleA(), 16, 10, 98, 110);

            retryLevelBtn.setText("↻  RETRY LEVEL " + state.getCurrentLevel().getLevelNumber());
            retryLevelBtn.setVisible(true);
            retryLevelBtn.setManaged(true);
            restartFullBtn.getStyleClass().setAll("secondary-btn");
            audio.play(RetroSoundEngine.Sfx.GAME_OVER);
        }

        if (state.isPracticeMode()) {
            leaderboardStatusLabel.setText("PRACTICE / TRIAL MODE  •  NOT RECORDED ON LEADERBOARDS");
            leaderboardStatusLabel.setStyle("-fx-text-fill: #B8ACC9;");
            leaderboardBtn.setVisible(false);
            leaderboardBtn.setManaged(false);
        } else {
            String rankSuffix = recordedLeaderboardRank > 0
                    ? "RANK #" + recordedLeaderboardRank
                    : "RECORDED";
            leaderboardStatusLabel.setText("🏆 FULL PLAY (" + state.getPlayerName() + ")  •  LEADERBOARD " + rankSuffix);
            leaderboardStatusLabel.setStyle("-fx-text-fill: #64F5B8; -fx-border-color: #3CE09B;");
            leaderboardBtn.setVisible(true);
            leaderboardBtn.setManaged(true);
        }

        rankLabel.setText("TITLE: " + state.computeOlympusRank());
        statsLabel.setText(String.format(
                "Final Score: %,d   •   Highest Level: %d   •   Accuracy: %.0f%% (%d/%d)   •   Best Streak: %d",
                state.getScore(),
                state.getHighestLevelReached(),
                state.getOverallAccuracyPercent(),
                state.getTotalCorrect(),
                state.getTotalAnswered(),
                state.getBestStreak()
        ));
    }
}
