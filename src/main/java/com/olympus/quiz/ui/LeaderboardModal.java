package com.olympus.quiz.ui;

import com.olympus.quiz.audio.RetroSoundEngine;
import com.olympus.quiz.data.SaveDataManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;

/**
 * Reusable Greek-stone Hall of Fame Leaderboards modal showing:
 * Rank | Name | Score | Highest Level (Full Play runs only).
 */
public final class LeaderboardModal extends VBox {

    private final SaveDataManager saveManager;
    private final VBox rowsBox = new VBox(6);

    public LeaderboardModal(RetroSoundEngine audio, SaveDataManager saveManager) {
        this.saveManager = saveManager;
        setAlignment(Pos.CENTER);
        setStyle("-fx-background-color: rgba(8, 6, 14, 0.86);");
        setPadding(new Insets(28));
        setVisible(false);

        VBox modal = new VBox(14);
        modal.getStyleClass().add("stone-card-glow");
        modal.setMaxWidth(820);
        modal.setMaxHeight(600);
        modal.setPadding(new Insets(24, 28, 22, 28));

        Label heading = new Label("🏆 OLYMPUS LEADERBOARDS");
        heading.getStyleClass().add("section-heading");

        Label note = new Label("Full Play Ranked Hall of Fame  •  Trial / Practice runs are not recorded.");
        note.getStyleClass().add("subtitle-text");

        // Column Headers: Rank | Name | Score | Highest Level
        GridPane headerRow = createTableRow(true, false);
        headerRow.add(headerCell("RANK"), 0, 0);
        headerRow.add(headerCell("NAME"), 1, 0);
        headerRow.add(headerCell("SCORE"), 2, 0);
        headerRow.add(headerCell("HIGHEST LEVEL"), 3, 0);

        ScrollPane scroll = new ScrollPane(rowsBox);
        scroll.setFitToWidth(true);
        VBox.setVgrow(scroll, Priority.ALWAYS);

        Button closeBtn = new Button("CLOSE LEADERBOARDS");
        closeBtn.getStyleClass().add("gold-btn");
        closeBtn.setOnAction(e -> {
            audio.play(RetroSoundEngine.Sfx.UI_CLICK);
            setVisible(false);
        });

        HBox footer = new HBox(closeBtn);
        footer.setAlignment(Pos.CENTER_RIGHT);

        modal.getChildren().addAll(heading, note, headerRow, scroll, footer);
        getChildren().add(modal);
    }

    public void showModal(int highlightRank) {
        refresh(highlightRank);
        setVisible(true);
    }

    public void refresh(int highlightRank) {
        rowsBox.getChildren().clear();
        List<SaveDataManager.LeaderboardEntry> entries = saveManager.getLeaderboard();

        if (entries.isEmpty()) {
            Label empty = new Label("No Full Play warriors ranked yet.\nClick \"BEGIN FULL ODYSSEY\" and enter your name to claim Rank #1!");
            empty.setWrapText(true);
            empty.setStyle("-fx-font-family: Consolas; -fx-font-size: 13px; -fx-text-fill: #B8ACC9; -fx-padding: 36 16 36 16; -fx-text-alignment: center;");
            VBox wrap = new VBox(empty);
            wrap.setAlignment(Pos.CENTER);
            rowsBox.getChildren().add(wrap);
            return;
        }

        for (int i = 0; i < entries.size(); i++) {
            int rank = i + 1;
            SaveDataManager.LeaderboardEntry entry = entries.get(i);
            boolean highlight = (rank == highlightRank);

            GridPane row = createTableRow(false, highlight);

            String rankText = switch (rank) {
                case 1 -> "🥇 #1";
                case 2 -> "🥈 #2";
                case 3 -> "🥉 #3";
                default -> "#" + rank;
            };
            String rankColor = switch (rank) {
                case 1 -> "#FFE169";
                case 2 -> "#DCE3F0";
                case 3 -> "#E39B62";
                default -> "#B8ACC9";
            };
            String levelColor = switch (entry.highestLevel) {
                case 3 -> "#C78CFF";
                case 2 -> "#4AC9B0";
                default -> "#E5A93C";
            };

            row.add(cell(rankText, rankColor, true), 0, 0);
            row.add(cell(entry.name, highlight ? "#FFF6D6" : "#F3EAD8", true), 1, 0);
            row.add(cell(String.format("%,d", entry.score), "#64F5B8", true), 2, 0);
            row.add(cell(entry.highestLevelDisplay(), levelColor, false), 3, 0);

            rowsBox.getChildren().add(row);
        }
    }

    private GridPane createTableRow(boolean header, boolean highlight) {
        GridPane grid = new GridPane();
        grid.setHgap(12);
        if (header) {
            grid.getStyleClass().add("leaderboard-header");
        } else if (highlight) {
            grid.getStyleClass().add("leaderboard-row-highlight");
        } else {
            grid.getStyleClass().add("leaderboard-row");
        }

        ColumnConstraints cRank = new ColumnConstraints();
        cRank.setPercentWidth(15);
        ColumnConstraints cName = new ColumnConstraints();
        cName.setPercentWidth(37);
        ColumnConstraints cScore = new ColumnConstraints();
        cScore.setPercentWidth(20);
        ColumnConstraints cLevel = new ColumnConstraints();
        cLevel.setPercentWidth(28);
        grid.getColumnConstraints().addAll(cRank, cName, cScore, cLevel);
        return grid;
    }

    private Label headerCell(String text) {
        Label lbl = new Label(text);
        lbl.setStyle("-fx-font-family: Consolas; -fx-font-weight: bold; -fx-font-size: 12px; -fx-text-fill: #F2D28B;");
        return lbl;
    }

    private Label cell(String text, String colorHex, boolean bold) {
        Label lbl = new Label(text);
        lbl.setStyle("-fx-font-family: Consolas; -fx-font-size: 13px; "
                + (bold ? "-fx-font-weight: bold; " : "")
                + "-fx-text-fill: " + colorHex + ";");
        return lbl;
    }
}
