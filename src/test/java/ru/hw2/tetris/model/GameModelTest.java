package ru.hw2.tetris.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import org.junit.jupiter.api.Test;

class GameModelTest {

    /** Модель с заданной последовательностью фигур; когда она кончается — выдаётся T. */
    private static GameModel modelWith(Tetromino... sequence) {
        Deque<Tetromino> queue = new ArrayDeque<>(List.of(sequence));
        GameModel m = new GameModel(() -> queue.isEmpty() ? Tetromino.T : queue.poll());
        m.start();
        return m;
    }

    private static int occupiedCount(GameModel m) {
        int n = 0;
        for (int r = 0; r < GameModel.ROWS; r++) {
            for (int c = 0; c < GameModel.COLS; c++) {
                if (m.cell(r, c) != 0) {
                    n++;
                }
            }
        }
        return n;
    }

    @Test
    void fieldIs10x20() {
        assertEquals(10, GameModel.COLS);
        assertEquals(20, GameModel.ROWS);
    }

    @Test
    void allSevenTetrominoesHaveFourDistinctCellsInEveryRotation() {
        assertEquals(7, Tetromino.values().length);
        for (Tetromino t : Tetromino.values()) {
            for (int rot = 0; rot < 4; rot++) {
                Set<String> cells = new HashSet<>();
                for (int[] rc : t.cells(rot)) {
                    assertTrue(rc[0] >= 0 && rc[0] < t.size() && rc[1] >= 0 && rc[1] < t.size());
                    cells.add(rc[0] + ":" + rc[1]);
                }
                assertEquals(4, cells.size(), t + " rot " + rot);
            }
        }
    }

    @Test
    void randomSourceProducesAllSevenTypes() {
        GameModel m = new GameModel(new Random(1)); // фиксированный seed
        Set<Tetromino> seen = new HashSet<>();
        for (int i = 0; i < 200; i++) {
            m.start(); // каждая новая партия берёт первую фигуру из случайного источника
            seen.add(m.activePiece().type());
        }
        assertEquals(7, seen.size());
    }

    @Test
    void newPieceAppearsAtTopAndFalls() {
        GameModel m = modelWith(Tetromino.T);
        assertEquals(GameState.PLAYING, m.state());
        int rowBefore = m.activePiece().row();
        assertTrue(m.tick());
        assertEquals(rowBefore + 1, m.activePiece().row());
    }

    @Test
    void shiftStopsAtLeftAndRightWalls() {
        GameModel m = modelWith(Tetromino.I);
        while (m.moveLeft()) {
            // двигаем до стены
        }
        int minCol = m.activeCells().stream().mapToInt(rc -> rc[1]).min().getAsInt();
        assertEquals(0, minCol);
        assertFalse(m.moveLeft());
        while (m.moveRight()) {
            // двигаем до другой стены
        }
        int maxCol = m.activeCells().stream().mapToInt(rc -> rc[1]).max().getAsInt();
        assertEquals(GameModel.COLS - 1, maxCol);
        assertFalse(m.moveRight());
    }

    @Test
    void shiftBlockedByOccupiedCell() {
        GameModel m = modelWith(Tetromino.O); // O стартует в столбцах 4-5, строки 0-1
        m.fillCell(0, 6, Tetromino.I);
        Piece before = m.activePiece();
        assertFalse(m.moveRight());
        assertEquals(before.col(), m.activePiece().col());
        assertTrue(m.moveLeft());
    }

    @Test
    void rotateTurnsPieceBy90Degrees() {
        GameModel m = modelWith(Tetromino.I);
        assertEquals(0, m.activePiece().rotation());
        assertTrue(m.rotate());
        assertEquals(1, m.activePiece().rotation());
        // вертикальная I: четыре клетки в одном столбце
        Set<Integer> cols = new HashSet<>();
        for (int[] rc : m.activeCells()) {
            cols.add(rc[1]);
        }
        assertEquals(1, cols.size());
    }

    @Test
    void rotateImpossibleNearWallLeavesPieceUnchanged() {
        GameModel m = modelWith(Tetromino.I);
        m.setActivePieceForTest(new Piece(Tetromino.I, 1, 5, 7)); // вертикальная I у правой стены (столбец 9)
        List<int[]> before = m.activeCells();
        assertFalse(m.rotate());
        assertEquals(1, m.activePiece().rotation());
        List<int[]> after = m.activeCells();
        for (int i = 0; i < 4; i++) {
            assertEquals(before.get(i)[0], after.get(i)[0]);
            assertEquals(before.get(i)[1], after.get(i)[1]);
        }
    }

    @Test
    void rotateImpossibleNearOccupiedCellLeavesPieceUnchanged() {
        GameModel m = modelWith(Tetromino.I);
        m.setActivePieceForTest(new Piece(Tetromino.I, 1, 5, 3)); // вертикаль в столбце 5, строки 5-8
        m.fillCell(7, 4, Tetromino.O);                            // мешает повороту в горизонталь (строка 7)
        assertFalse(m.rotate());
        assertEquals(1, m.activePiece().rotation());
    }

    @Test
    void pieceLocksWhenItCannotDescend() {
        GameModel m = modelWith(Tetromino.O, Tetromino.T);
        for (int i = 0; i < GameModel.ROWS - 2; i++) {
            assertTrue(m.tick());
        }
        assertEquals(0, occupiedCount(m));
        assertFalse(m.tick()); // спуск невозможен -> закрепление
        assertEquals(4, occupiedCount(m));
        assertNotNull(m.activePiece());
        assertEquals(Tetromino.T, m.activePiece().type()); // следующая фигура появилась сверху
        assertEquals(0, m.activePiece().row());
    }

    @Test
    void oneLineGivesHundredPoints() {
        GameModel m = modelWith(Tetromino.I, Tetromino.T);
        for (int c = 0; c < GameModel.COLS; c++) {
            if (c < 3 || c > 6) {
                m.fillCell(GameModel.ROWS - 1, c, Tetromino.O);
            }
        }
        for (int i = 0; i < GameModel.ROWS; i++) {
            m.tick(); // I падает горизонтально в столбцы 3-6 нижней строки
        }
        assertEquals(100, m.score());
        assertEquals(1, m.lines());
        assertEquals(0, occupiedCount(m)); // линия удалена, поле пусто
    }

    @Test
    void twoLinesAtOnceGiveTwoHundred() {
        GameModel m = modelWith(Tetromino.O, Tetromino.T);
        for (int r = GameModel.ROWS - 2; r < GameModel.ROWS; r++) {
            for (int c = 0; c < 8; c++) {
                m.fillCell(r, c, Tetromino.I);
            }
        }
        for (int i = 0; i < 4; i++) {
            m.moveRight(); // O из столбцов 4-5 в столбцы 8-9
        }
        for (int i = 0; i < GameModel.ROWS; i++) {
            m.tick();
        }
        assertEquals(200, m.score());
        assertEquals(2, m.lines());
    }

    @Test
    void fourLinesAtOnceGiveFourHundred() {
        GameModel m = modelWith(Tetromino.I, Tetromino.T);
        for (int r = GameModel.ROWS - 4; r < GameModel.ROWS; r++) {
            for (int c = 0; c < 9; c++) {
                m.fillCell(r, c, Tetromino.O);
            }
        }
        m.setActivePieceForTest(new Piece(Tetromino.I, 1, 0, 7)); // вертикальная I в столбце 9
        for (int i = 0; i < GameModel.ROWS; i++) {
            m.tick();
        }
        assertEquals(400, m.score());
        assertEquals(4, m.lines());
    }

    @Test
    void rowsAboveShiftDownKeepingOrder() {
        GameModel m = modelWith(Tetromino.O, Tetromino.T);
        for (int r = GameModel.ROWS - 2; r < GameModel.ROWS; r++) {
            for (int c = 0; c < 8; c++) {
                m.fillCell(r, c, Tetromino.I);
            }
        }
        m.fillCell(16, 0, Tetromino.S); // выше удаляемых строк
        m.fillCell(17, 0, Tetromino.Z);
        m.fillCell(17, 3, Tetromino.L);
        for (int i = 0; i < 4; i++) {
            m.moveRight();
        }
        for (int i = 0; i < GameModel.ROWS; i++) {
            m.tick();
        }
        assertEquals(2, m.lines());
        assertEquals(Tetromino.S.ordinal() + 1, m.cell(18, 0)); // было 16 -> 18
        assertEquals(Tetromino.Z.ordinal() + 1, m.cell(19, 0)); // было 17 -> 19
        assertEquals(Tetromino.L.ordinal() + 1, m.cell(19, 3));
        assertEquals(0, m.cell(17, 0));
        assertEquals(3, occupiedCount(m));
    }

    @Test
    void gameEndsWhenNextPieceDoesNotFit() {
        GameModel m = modelWith(Tetromino.O, Tetromino.T);
        m.fillCell(0, 4, Tetromino.I);                     // занято в стартовой позиции T
        m.setActivePieceForTest(new Piece(Tetromino.O, 0, 18, 0)); // O на полу
        assertEquals(GameState.PLAYING, m.state());
        m.tick();                                           // закрепление -> появление T невозможно
        assertEquals(GameState.FINISHED, m.state());
        assertFalse(m.finishReason().isEmpty());
        assertEquals(null, m.activePiece());
    }

    @Test
    void finishedGameIgnoresCommands() {
        GameModel m = modelWith(Tetromino.O, Tetromino.T);
        m.fillCell(0, 4, Tetromino.I);
        m.setActivePieceForTest(new Piece(Tetromino.O, 0, 18, 0));
        m.tick();
        assertEquals(GameState.FINISHED, m.state());
        int score = m.score();
        assertFalse(m.moveLeft());
        assertFalse(m.rotate());
        assertFalse(m.tick());
        assertFalse(m.softDrop());
        assertEquals(score, m.score());
        m.resume();
        assertEquals(GameState.FINISHED, m.state());
    }

    @Test
    void pauseFreezesModelAndIgnoresInput() {
        GameModel m = modelWith(Tetromino.T);
        m.tick();
        Piece p = m.activePiece();
        m.pause();
        assertEquals(GameState.PAUSED, m.state());
        assertFalse(m.tick());
        assertFalse(m.moveLeft());
        assertFalse(m.moveRight());
        assertFalse(m.rotate());
        assertFalse(m.softDrop());
        assertEquals(p, m.activePiece()); // тот же объект: ничего не менялось
        m.resume();
        assertEquals(GameState.PLAYING, m.state());
        assertTrue(m.tick());
    }

    @Test
    void newGameStartsWithEmptyFieldAndZeroScore() {
        GameModel m = modelWith(Tetromino.I, Tetromino.T);
        for (int c = 0; c < GameModel.COLS; c++) {
            if (c < 3 || c > 6) {
                m.fillCell(GameModel.ROWS - 1, c, Tetromino.O);
            }
        }
        m.fillCell(10, 0, Tetromino.J);
        for (int i = 0; i < GameModel.ROWS; i++) {
            m.tick();
        }
        assertEquals(100, m.score());
        m.start();
        assertEquals(GameState.PLAYING, m.state());
        assertEquals(0, m.score());
        assertEquals(0, m.lines());
        assertEquals(0, occupiedCount(m));
        assertNotNull(m.activePiece());
    }

    @Test
    void stateIsWaitingBeforeStart() {
        GameModel m = new GameModel(new Random(5));
        assertEquals(GameState.WAITING, m.state());
        assertFalse(m.moveLeft());
        assertFalse(m.tick());
    }
}
