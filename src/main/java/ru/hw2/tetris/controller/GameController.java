package ru.hw2.tetris.controller;

import java.io.IOException;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.input.KeyEvent;
import javafx.util.Duration;
import ru.hw2.tetris.model.GameModel;
import ru.hw2.tetris.model.GameState;
import ru.hw2.tetris.storage.ResultStorage;
import ru.hw2.tetris.storage.SoundPlayer;
import ru.hw2.tetris.view.GameView;

/** Связывает модель, отображение, таймер, запись результата и звук. */
public final class GameController {
    private static final Duration TICK = Duration.millis(500);

    private final GameModel model;
    private final GameView view;
    private final ResultStorage storage;
    private final SoundPlayer sound;
    /** Единственный таймер на всё приложение: при новой партии он перезапускается, а не создаётся заново. */
    private final Timeline timeline;
    private boolean resultRecorded;

    public GameController(GameModel model, GameView view, ResultStorage storage, SoundPlayer sound) {
        this.model = model;
        this.view = view;
        this.storage = storage;
        this.sound = sound;
        this.timeline = new Timeline(new KeyFrame(TICK, e -> onTick()));
        this.timeline.setCycleCount(Timeline.INDEFINITE);

        // Обработчики назначаются один раз и при новой партии не добавляются повторно.
        view.startButton().setOnAction(e -> startNewGame());
        view.newGameButton().setOnAction(e -> startNewGame());
        view.pauseButton().setOnAction(e -> togglePause());
        view.exitButton().setOnAction(e -> Platform.exit());
        view.exitFromStartButton().setOnAction(e -> Platform.exit());
        view.render(model);
    }

    public void attach(Scene scene) {
        scene.setOnKeyPressed(this::onKey);
    }

    /** Новая партия: сброс модели, флага записи и таймера. Запись результата не создаётся. */
    public void startNewGame() {
        timeline.stop();
        resultRecorded = false;
        model.start();
        view.showGame();
        view.render(model);
        if (model.state() == GameState.FINISHED) {
            finishGame();
        } else {
            timeline.playFromStart();
        }
    }

    private void onTick() {
        model.tick();
        afterAction();
    }

    private void onKey(KeyEvent event) {
        switch (event.getCode()) {
            case LEFT -> model.moveLeft();
            case RIGHT -> model.moveRight();
            case UP -> model.rotate();
            case DOWN -> model.softDrop();
            case P -> togglePause();
            default -> {
                return;
            }
        }
        event.consume();
        afterAction();
    }

    private void togglePause() {
        if (model.state() == GameState.PLAYING) {
            model.pause();
            timeline.pause();
        } else if (model.state() == GameState.PAUSED) {
            model.resume();
            timeline.play();
        }
        view.render(model);
    }

    private void afterAction() {
        view.render(model);
        if (model.state() == GameState.FINISHED) {
            finishGame();
        }
    }

    /** Завершение партии: ровно одна запись в файл и один запуск звука. */
    private void finishGame() {
        if (resultRecorded) {
            return;
        }
        resultRecorded = true;
        timeline.stop();

        String saveStatus;
        try {
            storage.append(model.score(), ResultStorage.RESULT_GAME_OVER);
            saveStatus = "Результат записан в файл: " + storage.file();
        } catch (IOException | RuntimeException e) {
            saveStatus = "Не удалось сохранить результат: " + e.getMessage();
        }

        String soundStatus = sound.play() ? "" : "Звук недоступен: " + sound.error();
        view.showFinished(model, saveStatus, soundStatus);
    }
}
