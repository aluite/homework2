package ru.hw2.tetris.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import ru.hw2.tetris.model.GameModel;
import ru.hw2.tetris.model.GameState;

/** Отображение: стартовый экран, поле со счётом, пауза и экран завершения. Правил игры здесь нет. */
public final class GameView {
    private static final int CELL = 30;
    private static final Color[] COLORS = {
            Color.CYAN, Color.GOLD, Color.MEDIUMPURPLE, Color.LIMEGREEN,
            Color.TOMATO, Color.DODGERBLUE, Color.ORANGE
    };

    private final StackPane root = new StackPane();
    private final Canvas canvas = new Canvas(GameModel.COLS * CELL, GameModel.ROWS * CELL);
    private final Label scoreLabel = new Label();
    private final Label linesLabel = new Label();
    private final Label stateLabel = new Label();
    private final Button pauseButton = new Button("Пауза (P)");

    private final Button startButton = new Button("Начать игру");
    private final Button newGameButton = new Button("Новая игра");
    private final Button exitButton = new Button("Выход");
    private final Button exitFromStartButton = new Button("Выход");

    private final VBox startScreen = new VBox(12);
    private final VBox finishScreen = new VBox(12);
    private final Label finishReasonLabel = new Label();
    private final Label finishScoreLabel = new Label();
    private final Label finishLinesLabel = new Label();
    private final Label saveStatusLabel = new Label();
    private final Label soundStatusLabel = new Label();

    public GameView() {
        buildGameScreen();
        buildStartScreen();
        buildFinishScreen();
        for (Button b : new Button[]{pauseButton, startButton, newGameButton, exitButton, exitFromStartButton}) {
            b.setFocusTraversable(false); // чтобы стрелки и пробел не уходили на кнопки
        }
        showStart();
    }

    public StackPane root() {
        return root;
    }

    public Button startButton() {
        return startButton;
    }

    public Button pauseButton() {
        return pauseButton;
    }

    public Button newGameButton() {
        return newGameButton;
    }

    public Button exitButton() {
        return exitButton;
    }

    public Button exitFromStartButton() {
        return exitFromStartButton;
    }

    private void buildGameScreen() {
        BorderPane game = new BorderPane();
        game.setPadding(new Insets(10));
        VBox side = new VBox(14);
        side.setPadding(new Insets(0, 0, 0, 16));
        side.setMinWidth(190);
        for (Label l : new Label[]{scoreLabel, linesLabel, stateLabel}) {
            l.setFont(Font.font("System", FontWeight.BOLD, 18));
        }
        Label help = new Label("← → сдвиг\n↑ поворот\n↓ ускорить\nP пауза");
        help.setFont(Font.font(14));
        side.getChildren().addAll(scoreLabel, linesLabel, stateLabel, pauseButton, help);
        game.setCenter(canvas);
        game.setRight(side);
        game.setStyle("-fx-background-color: #20232a;");
        scoreLabel.setTextFill(Color.WHITE);
        linesLabel.setTextFill(Color.WHITE);
        stateLabel.setTextFill(Color.GOLD);
        help.setTextFill(Color.LIGHTGRAY);
        root.getChildren().add(game);
    }

    private void buildStartScreen() {
        startScreen.setAlignment(Pos.CENTER);
        startScreen.setPadding(new Insets(20));
        startScreen.setStyle("-fx-background-color: rgba(20,22,28,0.96);");
        Label title = new Label("ТЕТРИС");
        title.setFont(Font.font("System", FontWeight.BOLD, 36));
        title.setTextFill(Color.WHITE);
        Label rules = new Label(
                "Правила: фигуры падают сверху вниз по полю 10×20.\n"
                        + "Заполненная горизонтальная линия удаляется.\n"
                        + "За каждую линию — 100 очков, за k линий сразу — 100×k.\n"
                        + "Игра заканчивается, если новая фигура не помещается.\n\n"
                        + "Управление: ← → — сдвиг, ↑ — поворот на 90°,\n"
                        + "↓ — ускоренное падение, P — пауза.");
        rules.setTextFill(Color.LIGHTGRAY);
        rules.setFont(Font.font(15));
        rules.setTextAlignment(TextAlignment.CENTER);
        startScreen.getChildren().addAll(title, rules, startButton, exitFromStartButton);
        root.getChildren().add(startScreen);
    }

    private void buildFinishScreen() {
        finishScreen.setAlignment(Pos.CENTER);
        finishScreen.setPadding(new Insets(20));
        finishScreen.setStyle("-fx-background-color: rgba(20,22,28,0.92);");
        Label title = new Label("Игра окончена");
        title.setFont(Font.font("System", FontWeight.BOLD, 32));
        title.setTextFill(Color.WHITE);
        for (Label l : new Label[]{finishReasonLabel, finishScoreLabel, finishLinesLabel,
                saveStatusLabel, soundStatusLabel}) {
            l.setTextFill(Color.LIGHTGRAY);
            l.setFont(Font.font(15));
            l.setWrapText(true);
            l.setTextAlignment(TextAlignment.CENTER);
            l.setMaxWidth(420);
        }
        finishScoreLabel.setFont(Font.font("System", FontWeight.BOLD, 22));
        finishScoreLabel.setTextFill(Color.GOLD);
        finishScreen.getChildren().addAll(title, finishReasonLabel, finishScoreLabel, finishLinesLabel,
                saveStatusLabel, soundStatusLabel, newGameButton, exitButton);
        root.getChildren().add(finishScreen);
    }

    // ---------- переключение экранов ----------

    public void showStart() {
        startScreen.setVisible(true);
        finishScreen.setVisible(false);
    }

    public void showGame() {
        startScreen.setVisible(false);
        finishScreen.setVisible(false);
    }

    public void showFinished(GameModel model, String saveStatus, String soundStatus) {
        startScreen.setVisible(false);
        finishScreen.setVisible(true);
        finishReasonLabel.setText("Причина окончания: " + model.finishReason());
        finishScoreLabel.setText("Итоговый счёт: " + model.score());
        finishLinesLabel.setText("Удалено линий: " + model.lines());
        saveStatusLabel.setText(saveStatus);
        soundStatusLabel.setText(soundStatus);
    }

    // ---------- отрисовка поля ----------

    public void render(GameModel model) {
        scoreLabel.setText("Счёт: " + model.score());
        linesLabel.setText("Линии: " + model.lines());
        stateLabel.setText(switch (model.state()) {
            case WAITING -> "Ожидание";
            case PLAYING -> "Игра";
            case PAUSED -> "ПАУЗА";
            case FINISHED -> "Завершено";
        });
        pauseButton.setText(model.state() == GameState.PAUSED ? "Продолжить (P)" : "Пауза (P)");
        pauseButton.setDisable(model.state() != GameState.PLAYING && model.state() != GameState.PAUSED);

        GraphicsContext g = canvas.getGraphicsContext2D();
        g.setFill(Color.web("#14161b"));
        g.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
        g.setStroke(Color.web("#2a2e37"));
        for (int r = 0; r <= GameModel.ROWS; r++) {
            g.strokeLine(0, r * CELL, GameModel.COLS * CELL, r * CELL);
        }
        for (int c = 0; c <= GameModel.COLS; c++) {
            g.strokeLine(c * CELL, 0, c * CELL, GameModel.ROWS * CELL);
        }
        for (int r = 0; r < GameModel.ROWS; r++) {
            for (int c = 0; c < GameModel.COLS; c++) {
                int v = model.cell(r, c);
                if (v != 0) {
                    drawCell(g, r, c, COLORS[v - 1]);
                }
            }
        }
        if (model.activePiece() != null) {
            Color color = COLORS[model.activePiece().type().ordinal()];
            for (int[] rc : model.activeCells()) {
                drawCell(g, rc[0], rc[1], color);
            }
        }
        if (model.state() == GameState.PAUSED) {
            g.setFill(Color.rgb(0, 0, 0, 0.55));
            g.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
            g.setFill(Color.WHITE);
            g.setFont(Font.font("System", FontWeight.BOLD, 32));
            g.setTextAlign(javafx.scene.text.TextAlignment.CENTER);
            g.fillText("ПАУЗА", canvas.getWidth() / 2, canvas.getHeight() / 2);
        }
    }

    private void drawCell(GraphicsContext g, int row, int col, Color color) {
        g.setFill(color);
        g.fillRect(col * CELL + 1, row * CELL + 1, CELL - 2, CELL - 2);
    }
}
