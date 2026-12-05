package ru.hw2.tetris.model;

import java.util.List;
import java.util.Random;
import java.util.function.Supplier;

/** Модель игры «Тетрис»: поле 10x20, фигуры, очки. Не зависит от JavaFX. */
public final class GameModel {
    public static final int COLS = 10;
    public static final int ROWS = 20;
    public static final int POINTS_PER_LINE = 100;

    private final Supplier<Tetromino> source;
    /** 0 — пусто, иначе номер типа фигуры + 1. */
    private final int[][] grid = new int[ROWS][COLS];

    private Piece active;
    private int score;
    private int lines;
    private GameState state = GameState.WAITING;
    private String finishReason = "";

    /** Случайный выбор одной из семи фигур; seed задаётся через Random. */
    public GameModel(Random random) {
        this(() -> Tetromino.values()[random.nextInt(Tetromino.values().length)]);
    }

    /** Источник фигур задаётся извне (для воспроизводимых проверок). */
    public GameModel(Supplier<Tetromino> source) {
        this.source = source;
    }

    // ---------- управление партией ----------

    /** Начинает новую партию: сбрасывает поле, счёт, линии и состояние. */
    public void start() {
        for (int[] row : grid) {
            java.util.Arrays.fill(row, 0);
        }
        score = 0;
        lines = 0;
        finishReason = "";
        active = null;
        state = GameState.PLAYING;
        spawn();
    }

    public void pause() {
        if (state == GameState.PLAYING) {
            state = GameState.PAUSED;
        }
    }

    public void resume() {
        if (state == GameState.PAUSED) {
            state = GameState.PLAYING;
        }
    }

    // ---------- команды игрока ----------

    public boolean moveLeft() {
        return tryMove(0, -1);
    }

    public boolean moveRight() {
        return tryMove(0, 1);
    }

    /** Поворот на 90° по часовой. Если невозможен — фигура остаётся без изменений. */
    public boolean rotate() {
        if (state != GameState.PLAYING || active == null) {
            return false;
        }
        Piece candidate = active.rotated();
        if (fits(candidate)) {
            active = candidate;
            return true;
        }
        return false;
    }

    /** Ускоренное падение на одну клетку; если спуститься нельзя — фигура закрепляется. */
    public boolean softDrop() {
        return descendOrLock();
    }

    /** Шаг гравитации по таймеру. */
    public boolean tick() {
        return descendOrLock();
    }

    // ---------- состояние для отображения ----------

    public GameState state() {
        return state;
    }

    public int score() {
        return score;
    }

    public int lines() {
        return lines;
    }

    public String finishReason() {
        return finishReason;
    }

    /** Содержимое клетки закреплённого поля: 0 — пусто, иначе номер типа + 1. */
    public int cell(int row, int col) {
        return grid[row][col];
    }

    public Piece activePiece() {
        return active;
    }

    public List<int[]> activeCells() {
        return active == null ? List.of() : active.cells();
    }

    // ---------- внутренняя логика ----------

    private boolean tryMove(int dRow, int dCol) {
        if (state != GameState.PLAYING || active == null) {
            return false;
        }
        Piece candidate = active.moved(dRow, dCol);
        if (fits(candidate)) {
            active = candidate;
            return true;
        }
        return false;
    }

    private boolean descendOrLock() {
        if (state != GameState.PLAYING || active == null) {
            return false;
        }
        Piece candidate = active.moved(1, 0);
        if (fits(candidate)) {
            active = candidate;
            return true;
        }
        lockActive();
        return false;
    }

    private boolean fits(Piece piece) {
        for (int[] rc : piece.cells()) {
            int r = rc[0];
            int c = rc[1];
            if (r < 0 || r >= ROWS || c < 0 || c >= COLS || grid[r][c] != 0) {
                return false;
            }
        }
        return true;
    }

    private void lockActive() {
        int value = active.type().ordinal() + 1;
        for (int[] rc : active.cells()) {
            grid[rc[0]][rc[1]] = value;
        }
        active = null;
        int cleared = clearFullLines();
        score += POINTS_PER_LINE * cleared;
        lines += cleared;
        spawn();
    }

    /** Удаляет все заполненные строки; верхние клетки сдвигаются вниз с сохранением порядка. */
    private int clearFullLines() {
        int[][] result = new int[ROWS][COLS];
        int target = ROWS - 1;
        int cleared = 0;
        for (int r = ROWS - 1; r >= 0; r--) {
            boolean full = true;
            for (int c = 0; c < COLS; c++) {
                if (grid[r][c] == 0) {
                    full = false;
                    break;
                }
            }
            if (full) {
                cleared++;
            } else {
                System.arraycopy(grid[r], 0, result[target], 0, COLS);
                target--;
            }
        }
        for (int r = 0; r < ROWS; r++) {
            System.arraycopy(result[r], 0, grid[r], 0, COLS);
        }
        return cleared;
    }

    private void spawn() {
        Tetromino type = source.get();
        Piece piece = new Piece(type, 0, 0, (COLS - type.size()) / 2);
        if (fits(piece)) {
            active = piece;
        } else {
            active = null;
            state = GameState.FINISHED;
            finishReason = "Новая фигура не помещается в стартовую позицию";
        }
    }

    // ---------- вспомогательные методы для проверок (тот же пакет) ----------

    void fillCell(int row, int col, Tetromino type) {
        grid[row][col] = type.ordinal() + 1;
    }

    void setActivePieceForTest(Piece piece) {
        this.active = piece;
    }
}
