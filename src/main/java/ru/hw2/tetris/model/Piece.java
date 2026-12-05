package ru.hw2.tetris.model;

import java.util.ArrayList;
import java.util.List;

/** Неизменяемая падающая фигура: тип, поворот и положение левого верхнего угла рамки. */
public final class Piece {
    private final Tetromino type;
    private final int rotation;
    private final int row;
    private final int col;

    public Piece(Tetromino type, int rotation, int row, int col) {
        this.type = type;
        this.rotation = ((rotation % 4) + 4) % 4;
        this.row = row;
        this.col = col;
    }

    public Tetromino type() {
        return type;
    }

    public int rotation() {
        return rotation;
    }

    public int row() {
        return row;
    }

    public int col() {
        return col;
    }

    public Piece moved(int dRow, int dCol) {
        return new Piece(type, rotation, row + dRow, col + dCol);
    }

    public Piece rotated() {
        return new Piece(type, rotation + 1, row, col);
    }

    /** Абсолютные клетки поля: {строка, столбец}. */
    public List<int[]> cells() {
        List<int[]> list = new ArrayList<>(4);
        for (int[] rc : type.cells(rotation)) {
            list.add(new int[]{row + rc[0], col + rc[1]});
        }
        return list;
    }
}
