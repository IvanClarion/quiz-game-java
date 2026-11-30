package com.olympus.quiz.ui;

import com.olympus.quiz.audio.RetroSoundEngine;
import com.olympus.quiz.graphics.PixelSpriteFactory;
import com.olympus.quiz.model.DifficultyLevel;
import com.olympus.quiz.model.EnemyDefinition;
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
 * Act introduction screen previewing the level's 3 Greek mythology foes,
 * Java question theme, and damage per wrong answer before entering Stage 1.
 */
public final class LevelIntroView extends VBox {

    private final RetroSoundEngine audio;
    private final Label actLabel = new Label();
    private final Label titleLabel = new Label();
    private final Label metaLabel = new Label();
    private final HBox enemyPreviewRow = new HBox(22);
    private final Button enterBtn = new Button("⚔  ENTER STAGE 1  [ENTER]");

    private Runnable onEnterArena;

    public LevelIntroView(RetroSoundEngine audio) {
        this.audio = audio;
        getStyleClass().add("screen-container");
        setAlignment(Pos.CENTER);
        setSpacing(20);
        setPadding(new Insets(36));

        actLabel.getStyleClass().add("badge-pill");
        titleLabel.getStyleClass().add("title-heading");
        metaLabel.getStyleClass().add("subtitle-text");

        enemyPreviewRow.setAlignment(Pos.CENTER);

        enterBtn.getStyleClass().add("gold-btn");
        enterBtn.setOnAction(e -> triggerEnter());

        getChildren().addAll(actLabel, titleLabel, metaLabel, enemyPreviewRow, enterBtn);
    }

    public void configure(DifficultyLevel level, Runnable onEnterArena) {
        this.onEnterArena = onEnterArena;
        actLabel.setText(level.getActTitle());
        titleLabel.setText("LEVEL " + level.getLevelNumber() + ": " + level.getTierTitle().toUpperCase());
        metaLabel.setText(String.format(
                "DIFFICULTY: %s   •   TOPIC: %s   •   HIT: %s HP   •   TIMER: %s / QUESTION",
                level.getDifficultyName(),
                level.getTopicLabel().toUpperCase(),
                level.getDamageFormatted(),
                level.getTimeLimitLabel().toUpperCase()
        ));

        enemyPreviewRow.getChildren().clear();
        for (EnemyDefinition enemy : EnemyDefinition.forLevel(level)) {
            enemyPreviewRow.getChildren().add(createEnemyPreviewCard(enemy));
        }
    }

    public void triggerEnter() {
        audio.play(RetroSoundEngine.Sfx.UI_CLICK);
        if (onEnterArena != null) {
            onEnterArena.run();
        }
    }

    private VBox createEnemyPreviewCard(EnemyDefinition enemy) {
        VBox card = new VBox(8);
        card.getStyleClass().add("stone-card");
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(18, 20, 18, 20));
        card.setPrefWidth(290);

        Label stages = new Label(enemy.getStageRangeLabel().toUpperCase() + "  •  " + enemy.getRankBadge());
        stages.setStyle("-fx-font-family: Consolas; -fx-font-weight: bold; -fx-font-size: 11px; -fx-text-fill: "
                + enemy.getAuraHex() + ";");

        Canvas portrait = new Canvas(108, 118);
        GraphicsContext gc = portrait.getGraphicsContext2D();
        gc.setImageSmoothing(false);
        WritableImage sprite = PixelSpriteFactory.getEnemy(enemy).idleA();
        gc.drawImage(sprite, 6, 4, 96, 108);

        Label name = new Label(enemy.getDisplayName());
        name.setStyle("-fx-font-family: Georgia; -fx-font-weight: bold; -fx-font-size: 20px; -fx-text-fill: #FFF2D6;");

        Label sub = new Label(enemy.getTitle());
        sub.setStyle("-fx-font-family: Consolas; -fx-font-size: 11px; -fx-text-fill: #B8ACC9;");

        Label lore = new Label(enemy.getLore());
        lore.setWrapText(true);
        lore.setStyle("-fx-font-size: 12px; -fx-text-fill: #DDD5E8; -fx-text-alignment: center;");

        Label hpInfo = new Label("Hits to Defeat: " + enemy.getMaxPhaseHp() + "  •  " + enemy.getAttackName());
        hpInfo.getStyleClass().add("badge-pill");

        card.getChildren().addAll(stages, portrait, name, sub, lore, hpInfo);
        return card;
    }
}
