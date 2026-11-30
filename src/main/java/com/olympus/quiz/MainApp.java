package com.olympus.quiz;

import com.olympus.quiz.audio.RetroSoundEngine;
import com.olympus.quiz.data.QuestionRepository;
import com.olympus.quiz.data.SaveDataManager;
import com.olympus.quiz.graphics.PixelSpriteFactory;
import com.olympus.quiz.model.AnswerResult;
import com.olympus.quiz.model.DifficultyLevel;
import com.olympus.quiz.model.GameState;
import com.olympus.quiz.model.Question;
import com.olympus.quiz.ui.BattleScreenView;
import com.olympus.quiz.ui.EndScreenView;
import com.olympus.quiz.ui.LevelCompleteView;
import com.olympus.quiz.ui.LevelIntroView;
import com.olympus.quiz.ui.TitleScreenView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.net.URL;

/**
 * Main JavaFX Application entry point for Olympus Trials: Java Odyssey.
 */
public final class MainApp extends Application {

    private enum ActiveScreen {
        TITLE, LEVEL_INTRO, BATTLE, LEVEL_COMPLETE, END
    }

    private final GameState gameState = new GameState();
    private final QuestionRepository repository = new QuestionRepository();
    private final SaveDataManager saveManager = new SaveDataManager();
    private final RetroSoundEngine audio = new RetroSoundEngine();

    private final StackPane root = new StackPane();
    private TitleScreenView titleView;
    private LevelIntroView levelIntroView;
    private BattleScreenView battleView;
    private LevelCompleteView levelCompleteView;
    private EndScreenView endView;

    private ActiveScreen activeScreen = ActiveScreen.TITLE;
    private Question activeQuestion;

    @Override
    public void start(Stage stage) {
        titleView = new TitleScreenView(audio, saveManager, this::startFullOdyssey, this::startPracticeLevel);
        levelIntroView = new LevelIntroView(audio);
        battleView = new BattleScreenView(audio, this::showTitle);
        levelCompleteView = new LevelCompleteView(audio);
        endView = new EndScreenView(audio, saveManager);

        Scene scene = new Scene(root, 1280, 780);
        URL cssUrl = TitleScreenView.class.getResource("/com/olympus/quiz/ui/olympus.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }

        scene.setOnKeyPressed(e -> {
            KeyCode code = e.getCode();
            switch (activeScreen) {
                case BATTLE -> battleView.handleKeyPress(code);
                case LEVEL_INTRO -> {
                    if (code == KeyCode.ENTER || code == KeyCode.SPACE) {
                        levelIntroView.triggerEnter();
                    }
                }
                case LEVEL_COMPLETE -> {
                    if (code == KeyCode.ENTER || code == KeyCode.SPACE) {
                        levelCompleteView.triggerProceed();
                    }
                }
                default -> { }
            }
        });

        stage.setTitle("Olympus Trials: Java Odyssey — Greek Mythology 2D Quiz RPG");
        stage.setMinWidth(1060);
        stage.setMinHeight(700);
        stage.getIcons().add(PixelSpriteFactory.getHero().idleA());
        stage.setScene(scene);
        stage.setOnCloseRequest(e -> shutdown());

        showTitle();
        stage.show();
    }

    private void startFullOdyssey(String playerName) {
        gameState.startFullPlay(playerName);
        repository.resetDecks();
        showLevelIntro(gameState.getCurrentLevel());
    }

    private void startPracticeLevel(DifficultyLevel level) {
        gameState.startPracticeLevel(level);
        repository.resetDecks();
        showLevelIntro(level);
    }

    private void showTitleAndPromptFullPlay() {
        showTitle();
        titleView.openFullPlayNamePrompt();
    }

    private void showTitle() {
        battleView.stopArenaLoop();
        titleView.refreshRecords(saveManager);
        activeScreen = ActiveScreen.TITLE;
        root.getChildren().setAll(titleView);
        titleView.startAnimation();
        audio.playBgm(RetroSoundEngine.BgmTrack.MENU);
    }

    private void showLevelIntro(DifficultyLevel level) {
        titleView.stopAnimation();
        battleView.stopArenaLoop();
        levelIntroView.configure(level, this::enterBattle);
        activeScreen = ActiveScreen.LEVEL_INTRO;
        root.getChildren().setAll(levelIntroView);
        audio.playBgm(RetroSoundEngine.BgmTrack.forLevel(level));
    }

    private void enterBattle() {
        titleView.stopAnimation();
        battleView.resetArenaVisuals();
        activeScreen = ActiveScreen.BATTLE;
        root.getChildren().setAll(battleView);
        battleView.startArenaLoop();
        audio.playBgm(RetroSoundEngine.BgmTrack.forLevel(gameState.getCurrentLevel()));
        loadNextBattleQuestion();
    }

    private void loadNextBattleQuestion() {
        activeQuestion = repository.nextQuestion(gameState.getCurrentLevel());
        battleView.presentQuestion(
                gameState,
                activeQuestion,
                this::onAnswerChosen,
                this::onQuestionTimedOut,
                this::onContinueAfterFeedback
        );
    }

    private void onAnswerChosen(int selectedIndex) {
        AnswerResult result = gameState.submitAnswer(activeQuestion, selectedIndex);
        battleView.showAnswerFeedback(result);
    }

    private void onQuestionTimedOut() {
        AnswerResult result = gameState.submitTimeout(activeQuestion);
        battleView.showAnswerFeedback(result);
    }

    private void onContinueAfterFeedback() {
        if (gameState.isVictory() || gameState.isGameOver()) {
            int rank = -1;
            if (!gameState.isPracticeMode()) {
                rank = saveManager.recordFullPlayRun(
                        gameState.getPlayerName(),
                        gameState.getScore(),
                        gameState.getHighestLevelReached(),
                        gameState.getBestStreak(),
                        gameState.isVictory()
                );
            }
            showEndScreen(rank);
        } else if (gameState.isAwaitingNextLevel()) {
            showLevelComplete();
        } else {
            loadNextBattleQuestion();
        }
    }

    private void showLevelComplete() {
        battleView.stopArenaLoop();
        levelCompleteView.configure(gameState, () -> {
            DifficultyLevel nextLevel = gameState.proceedToNextLevel();
            showLevelIntro(nextLevel);
        });
        activeScreen = ActiveScreen.LEVEL_COMPLETE;
        root.getChildren().setAll(levelCompleteView);
    }

    private void showEndScreen(int recordedLeaderboardRank) {
        battleView.stopArenaLoop();
        audio.stopBgm();
        endView.configure(
                gameState,
                recordedLeaderboardRank,
                () -> {
                    gameState.retryCurrentLevel();
                    repository.resetDeck(gameState.getCurrentLevel());
                    showLevelIntro(gameState.getCurrentLevel());
                },
                this::showTitleAndPromptFullPlay,
                this::showTitle
        );
        activeScreen = ActiveScreen.END;
        root.getChildren().setAll(endView);
    }

    private void shutdown() {
        if (titleView != null) titleView.stopAnimation();
        if (battleView != null) battleView.stopArenaLoop();
        audio.shutdown();
    }

    @Override
    public void stop() {
        shutdown();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
