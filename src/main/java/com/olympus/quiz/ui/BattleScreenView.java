package com.olympus.quiz.ui;

import com.olympus.quiz.audio.RetroSoundEngine;
import com.olympus.quiz.graphics.BattleCanvasView;
import com.olympus.quiz.model.AnswerResult;
import com.olympus.quiz.model.DifficultyLevel;
import com.olympus.quiz.model.EnemyDefinition;
import com.olympus.quiz.model.GameState;
import com.olympus.quiz.model.Question;
import javafx.animation.AnimationTimer;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Primary Indie 2D Battle Screen combining the 60 FPS BattleCanvasView arena on top
 * and the Greek Stone Quiz & Output-Tracing Chamber below.
 */
public final class BattleScreenView extends VBox {

    private static final String[] CHOICE_KEYS = {"A", "B", "C", "D"};
    private static final double AUTO_ADVANCE_CORRECT_SEC = 1.15;
    private static final double AUTO_ADVANCE_DRAMATIC_SEC = 1.75;

    private final BattleCanvasView battleCanvas = new BattleCanvasView();
    private final RetroSoundEngine audio;

    // Utility strip
    private final Label loreLabel = new Label();
    private final Button soundBtn = new Button();

    // Quiz Chamber widgets
    private final Label topicBadge = new Label();
    private final Label damageBadge = new Label();
    private final Label stageProgressBadge = new Label();
    private final Label promptLabel = new Label();
    private final ScrollPane codeScrollPane = new ScrollPane();
    private final GridPane choicesGrid = new GridPane();
    private final List<Button> choiceButtons = new ArrayList<>();

    // Per-question countdown bar (below the choices)
    private final VBox timerContainer = new VBox(4);
    private final Label timerCaptionLabel = new Label("⏳ QUESTION TIMER");
    private final Label timerRemainingLabel = new Label("0:30");
    private final ProgressBar questionTimerBar = new ProgressBar(1.0);
    private AnimationTimer questionTimer;
    private long questionTimerStartNanos = 0L;
    private double questionTimerDurationSec = 30.0;
    private String currentTimerColorClass = "";

    // Feedback banner
    private final HBox feedbackBanner = new HBox(16);
    private final Label feedbackTitle = new Label();
    private final Label feedbackBody = new Label();
    private final ProgressBar autoAdvanceBar = new ProgressBar(0);
    private final Button continueBtn = new Button("SKIP → [SPACE]");

    private Question activeQuestion;
    private boolean awaitingAnswer = false;
    private AnswerResult lastResult;
    private Timeline autoAdvanceTimeline;

    private Consumer<Integer> onSubmitChoice;
    private Runnable onTimeout;
    private Runnable onContinueAfterFeedback;

    public BattleScreenView(RetroSoundEngine audio, Runnable onRetreatToTitle) {
        this.audio = audio;
        getStyleClass().add("screen-container");
        setSpacing(0);

        // 1. Live 2D Battle Arena Canvas (Top ~41% of screen)
        battleCanvas.setPrefHeight(295);
        battleCanvas.setMinHeight(240);

        // 2. Utility & Lore Strip
        HBox utilityBar = new HBox(12);
        utilityBar.getStyleClass().add("utility-bar");
        utilityBar.setAlignment(Pos.CENTER_LEFT);

        loreLabel.setStyle("-fx-font-family: Consolas; -fx-font-size: 12px; -fx-text-fill: #CBBEDB;");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label hint = new Label("[1-4 / A-D] Answer  •  [Space] Skip  •  [M] Mute");
        hint.setStyle("-fx-font-family: Consolas; -fx-font-size: 11px; -fx-text-fill: #8D81A3;");
        hint.setMinWidth(Region.USE_PREF_SIZE);

        updateSoundButton();
        soundBtn.getStyleClass().add("mini-btn");
        soundBtn.setMinWidth(Region.USE_PREF_SIZE);
        soundBtn.setOnAction(e -> {
            audio.toggleMute();
            updateSoundButton();
        });

        Button retreatBtn = new Button("⌂ TITLE");
        retreatBtn.getStyleClass().add("mini-btn");
        retreatBtn.setMinWidth(Region.USE_PREF_SIZE);
        retreatBtn.setOnAction(e -> {
            stopQuestionTimer();
            cancelAutoAdvance();
            audio.play(RetroSoundEngine.Sfx.UI_CLICK);
            onRetreatToTitle.run();
        });

        utilityBar.getChildren().addAll(loreLabel, spacer, hint, soundBtn, retreatBtn);

        // 3. Quiz & Combat Command Chamber
        VBox quizChamber = new VBox(10);
        quizChamber.setPadding(new Insets(12, 26, 16, 26));
        VBox.setVgrow(quizChamber, Priority.ALWAYS);

        // Badges row
        topicBadge.getStyleClass().add("badge-pill");
        damageBadge.getStyleClass().add("damage-pill");
        stageProgressBadge.getStyleClass().add("badge-pill");
        Region badgeSpacer = new Region();
        HBox.setHgrow(badgeSpacer, Priority.ALWAYS);
        HBox badgeRow = new HBox(10, topicBadge, stageProgressBadge, badgeSpacer, damageBadge);
        badgeRow.setAlignment(Pos.CENTER_LEFT);

        // Prompt
        promptLabel.getStyleClass().add("question-prompt");
        promptLabel.setWrapText(true);

        // Code Snippet Scroll Card (for Level 3 Output Tracing)
        codeScrollPane.setFitToWidth(true);
        codeScrollPane.setMaxHeight(196);
        codeScrollPane.setMinHeight(78);
        codeScrollPane.setStyle("-fx-background-color: transparent; -fx-padding: 0;");
        codeScrollPane.setVisible(false);
        codeScrollPane.setManaged(false);

        // 2x2 Grid of 4 Choice Battle Tablets
        choicesGrid.setHgap(12);
        choicesGrid.setVgap(10);
        ColumnConstraints col1 = new ColumnConstraints();
        col1.setPercentWidth(50);
        ColumnConstraints col2 = new ColumnConstraints();
        col2.setPercentWidth(50);
        choicesGrid.getColumnConstraints().addAll(col1, col2);

        for (int i = 0; i < Question.MAX_CHOICES; i++) {
            int idx = i;
            Button btn = new Button();
            btn.getStyleClass().add("choice-tablet");
            btn.setMaxWidth(Double.MAX_VALUE);
            btn.setMinHeight(50);
            btn.setWrapText(true);
            btn.setOnAction(e -> handleChoiceSelected(idx));
            choiceButtons.add(btn);
            choicesGrid.add(btn, i % 2, i / 2);
        }

        // Per-question countdown progress bar directly below the 4 choices
        timerCaptionLabel.setStyle("-fx-font-family: Consolas; -fx-font-weight: bold; -fx-font-size: 11px; -fx-text-fill: #B8ACC9;");
        timerRemainingLabel.setStyle("-fx-font-family: Consolas; -fx-font-weight: bold; -fx-font-size: 12px; -fx-text-fill: #45F0A8;");
        Region timerSpacer = new Region();
        HBox.setHgrow(timerSpacer, Priority.ALWAYS);
        HBox timerHeader = new HBox(8, timerCaptionLabel, timerSpacer, timerRemainingLabel);
        timerHeader.setAlignment(Pos.CENTER_LEFT);

        questionTimerBar.getStyleClass().addAll("question-timer-bar", "timer-green");
        questionTimerBar.setMaxWidth(Double.MAX_VALUE);
        timerContainer.getChildren().addAll(timerHeader, questionTimerBar);
        timerContainer.setPadding(new Insets(2, 0, 2, 0));

        // Feedback Banner (revealed after submitting an answer)
        feedbackBanner.setAlignment(Pos.CENTER_LEFT);
        feedbackBanner.setVisible(false);
        feedbackBanner.setManaged(false);

        VBox feedbackTextCol = new VBox(5);
        feedbackTitle.setWrapText(true);
        feedbackTitle.setStyle("-fx-font-family: Consolas; -fx-font-weight: bold; -fx-font-size: 14px;");
        feedbackBody.setWrapText(true);
        feedbackBody.setStyle("-fx-font-size: 13px; -fx-text-fill: #ECE5D8;");
        autoAdvanceBar.getStyleClass().add("auto-advance-bar");
        autoAdvanceBar.setMaxWidth(Double.MAX_VALUE);
        autoAdvanceBar.setPrefHeight(5);
        feedbackTextCol.getChildren().addAll(feedbackTitle, feedbackBody, autoAdvanceBar);
        HBox.setHgrow(feedbackTextCol, Priority.ALWAYS);

        continueBtn.getStyleClass().add("secondary-btn");
        continueBtn.setMinWidth(155);
        continueBtn.setOnAction(e -> triggerContinue(true));

        feedbackBanner.getChildren().addAll(feedbackTextCol, continueBtn);

        quizChamber.getChildren().addAll(badgeRow, promptLabel, codeScrollPane, choicesGrid, timerContainer, feedbackBanner);
        getChildren().addAll(battleCanvas, utilityBar, quizChamber);
    }

    public void startArenaLoop() {
        battleCanvas.startLoop();
    }

    public void stopArenaLoop() {
        stopQuestionTimer();
        cancelAutoAdvance();
        battleCanvas.stopLoop();
    }

    public void resetArenaVisuals() {
        stopQuestionTimer();
        cancelAutoAdvance();
        battleCanvas.clearEffects();
    }

    public void presentQuestion(GameState state,
                                Question question,
                                Consumer<Integer> onSubmitChoice,
                                Runnable onContinueAfterFeedback) {
        presentQuestion(state, question, onSubmitChoice, () -> {}, onContinueAfterFeedback);
    }

    public void presentQuestion(GameState state,
                                Question question,
                                Consumer<Integer> onSubmitChoice,
                                Runnable onTimeout,
                                Runnable onContinueAfterFeedback) {
        stopQuestionTimer();
        cancelAutoAdvance();
        this.activeQuestion = question;
        this.onSubmitChoice = onSubmitChoice;
        this.onTimeout = onTimeout;
        this.onContinueAfterFeedback = onContinueAfterFeedback;
        this.awaitingAnswer = true;
        this.lastResult = null;

        battleCanvas.syncFromState(state);

        DifficultyLevel level = state.getCurrentLevel();
        EnemyDefinition enemy = state.getCurrentEnemy();

        loreLabel.setText("⚔ " + enemy.getDisplayName() + " — " + enemy.getTitle() + "  |  " + enemy.getLore());
        topicBadge.setText(level.getTopicLabel().toUpperCase() + "  •  " + question.getTopic().toUpperCase());
        stageProgressBadge.setText("STAGE " + state.getCurrentStage() + " OF 10  •  "
                + enemy.getDisplayName().toUpperCase() + " (" + enemy.getRemainingPhaseHp(state.getCurrentStage())
                + "/" + enemy.getMaxPhaseHp() + " HITS LEFT)");
        damageBadge.setText("MISS PENALTY: " + level.getDamageFormatted() + " HP");
        promptLabel.setText(question.getPrompt());

        if (question.hasCodeSnippet()) {
            battleCanvas.setPrefHeight(238);
            codeScrollPane.setContent(SyntaxHighlighter.highlight(question.getCodeSnippet()));
            codeScrollPane.setVvalue(0);
            codeScrollPane.setVisible(true);
            codeScrollPane.setManaged(true);
        } else {
            battleCanvas.setPrefHeight(305);
            codeScrollPane.setContent(null);
            codeScrollPane.setVisible(false);
            codeScrollPane.setManaged(false);
        }

        List<String> choices = question.getChoices();
        for (int i = 0; i < choiceButtons.size(); i++) {
            Button btn = choiceButtons.get(i);
            btn.getStyleClass().removeAll("choice-correct", "choice-wrong");
            if (i < choices.size()) {
                btn.setText("[" + CHOICE_KEYS[i] + "]  " + choices.get(i));
                btn.setDisable(false);
                btn.setVisible(true);
                btn.setManaged(true);
            } else {
                btn.setVisible(false);
                btn.setManaged(false);
            }
        }

        feedbackBanner.setVisible(false);
        feedbackBanner.setManaged(false);
        updateSoundButton();
        startQuestionTimer(level.getQuestionTimeSeconds());
    }

    public void showAnswerFeedback(AnswerResult result) {
        stopQuestionTimer();
        this.awaitingAnswer = false;
        this.lastResult = result;

        for (int i = 0; i < choiceButtons.size(); i++) {
            Button btn = choiceButtons.get(i);
            btn.setDisable(true);
            if (i == result.correctIndex()) {
                btn.getStyleClass().add("choice-correct");
            } else if (i == result.selectedIndex() && !result.correct()) {
                btn.getStyleClass().add("choice-wrong");
            }
        }

        feedbackBanner.getStyleClass().removeAll("feedback-correct", "feedback-wrong");
        if (result.correct()) {
            battleCanvas.triggerHeroStrike(result);
            audio.play(result.enemyDefeated()
                    ? RetroSoundEngine.Sfx.ENEMY_DEFEATED
                    : RetroSoundEngine.Sfx.HERO_SLASH);

            feedbackBanner.getStyleClass().add("feedback-correct");
            feedbackTitle.setStyle("-fx-font-family: Consolas; -fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #64F5B8;");

            if (result.gameVictory()) {
                feedbackTitle.setText("⚡ OLYMPUS CONQUERED! ZEUS FALLS BEFORE YOUR JAVA MASTERY! (+" + result.pointsEarned() + " PTS)");
            } else if (result.levelCompleted()) {
                feedbackTitle.setText("🏆 LEVEL BOSS " + result.enemyBefore().getDisplayName().toUpperCase()
                        + " DEFEATED! AMBROSIA AWAITS! (+" + result.pointsEarned() + " PTS)");
            } else if (result.enemyDefeated()) {
                feedbackTitle.setText("⚔ " + result.enemyBefore().getDisplayName().toUpperCase()
                        + " VANQUISHED! NEXT FOE: " + result.enemyAfter().getDisplayName().toUpperCase()
                        + " (+" + result.pointsEarned() + " PTS)");
            } else {
                feedbackTitle.setText("✓ DIRECT STRIKE ON " + result.enemyBefore().getDisplayName().toUpperCase()
                        + "! (+" + result.pointsEarned() + " PTS  •  STREAK x" + result.currentStreak() + ")");
            }
        } else {
            battleCanvas.triggerEnemyStrike(result);
            audio.play(result.enemyBefore() == EnemyDefinition.ZEUS
                    ? RetroSoundEngine.Sfx.LIGHTNING_STRIKE
                    : RetroSoundEngine.Sfx.ENEMY_HIT);

            feedbackBanner.getStyleClass().add("feedback-wrong");
            feedbackTitle.setStyle("-fx-font-family: Consolas; -fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #FF788B;");

            String attack = result.enemyBefore().getDisplayName().toUpperCase()
                    + " STRIKES WITH " + result.enemyBefore().getAttackName().toUpperCase()
                    + "! (" + result.damageTakenFormatted() + " HP)";
            feedbackTitle.setText(result.timedOut() ? "⏱ TIME'S UP! " + attack : "✗ " + attack);
        }
        continueBtn.setText("SKIP → [SPACE]");

        feedbackBody.setText(result.explanation());
        feedbackBanner.setVisible(true);
        feedbackBanner.setManaged(true);

        double delaySec = (!result.correct() || result.enemyDefeated() || result.levelCompleted()
                || result.gameVictory() || result.gameOver())
                ? AUTO_ADVANCE_DRAMATIC_SEC
                : AUTO_ADVANCE_CORRECT_SEC;
        scheduleAutoAdvance(delaySec);
    }

    private void startQuestionTimer(int totalSeconds) {
        stopQuestionTimer();
        this.questionTimerDurationSec = totalSeconds;
        this.questionTimerStartNanos = System.nanoTime();
        applyTimerVisuals(totalSeconds, 1.0);

        questionTimer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (!awaitingAnswer) {
                    stopQuestionTimer();
                    return;
                }
                double elapsedSec = (now - questionTimerStartNanos) / 1_000_000_000.0;
                double remainingSec = Math.max(0.0, questionTimerDurationSec - elapsedSec);
                double fraction = remainingSec / questionTimerDurationSec;
                applyTimerVisuals(remainingSec, fraction);

                if (remainingSec <= 0.0) {
                    handleQuestionTimeout();
                }
            }
        };
        questionTimer.start();
    }

    private void stopQuestionTimer() {
        if (questionTimer != null) {
            questionTimer.stop();
            questionTimer = null;
        }
    }

    /** Updates countdown bar progress & color: Green (>50%), Yellow (25%-50%), Red (<=25%). */
    public void applyTimerVisuals(double remainingSec, double fraction) {
        double clamped = Math.max(0.0, Math.min(1.0, fraction));
        questionTimerBar.setProgress(clamped);

        String targetClass;
        String textColor;
        String statusPrefix;
        if (clamped > 0.50) {
            targetClass = "timer-green";
            textColor = "#45F0A8";
            statusPrefix = "⏳ TIME REMAINING";
        } else if (clamped > 0.25) {
            targetClass = "timer-yellow";
            textColor = "#FFE066";
            statusPrefix = "⏳ HALF TIME — HURRY!";
        } else {
            targetClass = "timer-red";
            textColor = "#FF5C72";
            statusPrefix = "🔥 ALMOST OUT OF TIME!";
        }

        if (!targetClass.equals(currentTimerColorClass)) {
            questionTimerBar.getStyleClass().removeAll("timer-green", "timer-yellow", "timer-red");
            questionTimerBar.getStyleClass().add(targetClass);
            currentTimerColorClass = targetClass;
        }

        int displaySec = (int) Math.ceil(remainingSec);
        int mins = displaySec / 60;
        int secs = displaySec % 60;
        timerCaptionLabel.setText(statusPrefix);
        timerRemainingLabel.setText(String.format("%d:%02d", mins, secs));
        timerRemainingLabel.setStyle("-fx-font-family: Consolas; -fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: " + textColor + ";");
    }

    private void handleQuestionTimeout() {
        stopQuestionTimer();
        if (!awaitingAnswer || onTimeout == null) return;
        awaitingAnswer = false;
        onTimeout.run();
    }

    private void scheduleAutoAdvance(double seconds) {
        cancelAutoAdvance();
        autoAdvanceBar.setProgress(0);
        autoAdvanceTimeline = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(autoAdvanceBar.progressProperty(), 0.0)),
                new KeyFrame(Duration.seconds(seconds), new KeyValue(autoAdvanceBar.progressProperty(), 1.0))
        );
        autoAdvanceTimeline.setOnFinished(e -> triggerContinue(false));
        autoAdvanceTimeline.play();
    }

    private void cancelAutoAdvance() {
        if (autoAdvanceTimeline != null) {
            autoAdvanceTimeline.stop();
            autoAdvanceTimeline = null;
        }
    }

    public void handleKeyPress(KeyCode code) {
        if (code == KeyCode.M) {
            audio.toggleMute();
            updateSoundButton();
            return;
        }
        if (awaitingAnswer && activeQuestion != null) {
            int chosen = switch (code) {
                case DIGIT1, NUMPAD1, A -> 0;
                case DIGIT2, NUMPAD2, B -> 1;
                case DIGIT3, NUMPAD3, C -> 2;
                case DIGIT4, NUMPAD4, D -> 3;
                default -> -1;
            };
            if (chosen >= 0 && chosen < activeQuestion.getChoices().size()) {
                handleChoiceSelected(chosen);
            }
        } else if (lastResult != null && (code == KeyCode.ENTER || code == KeyCode.SPACE)) {
            triggerContinue(true);
        }
    }

    private void handleChoiceSelected(int index) {
        if (!awaitingAnswer || onSubmitChoice == null) return;
        stopQuestionTimer();
        awaitingAnswer = false;
        onSubmitChoice.accept(index);
    }

    private void triggerContinue(boolean playClick) {
        cancelAutoAdvance();
        if (onContinueAfterFeedback == null) return;
        if (playClick) {
            audio.play(RetroSoundEngine.Sfx.UI_CLICK);
        }
        Runnable next = onContinueAfterFeedback;
        onContinueAfterFeedback = null;
        lastResult = null;
        next.run();
    }

    private void updateSoundButton() {
        soundBtn.setText(audio.isMuted() ? "🔇 MUTED" : "🔊 SFX ON");
    }
}
