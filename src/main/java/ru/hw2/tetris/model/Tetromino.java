package ru.hw2.tetris.model;

/** Семь тетромино. Каждая состоит из четырёх клеток внутри квадратной рамки size x size. */
public enum Tetromino {
    I(4, new int[][]{{1, 0}, {1, 1}, {1, 2}, {1, 3}}),
    O(2, new int[][]{{0, 0}, {0, 1}, {1, 0}, {1, 1}}),
    T(3, new int[][]{{0, 1}, {1, 0}, {1, 1}, {1, 2}}),
    S(3, new int[][]{{0, 1}, {0, 2}, {1, 0}, {1, 1}}),
    Z(3, new int[][]{{0, 0}, {0, 1}, {1, 1}, {1, 2}}),
    J(3, new int[][]{{0, 0}, {1, 0}, {1, 1}, {1, 2}}),
    L(3, new int[][]{{0, 2}, {1, 0}, {1, 1}, {1, 2}});

    private final int size;
    private final int[][] base;

    Tetromino(int size, int[][] base) {
        this.size = size;
        this.base = base;
    }

    public int size() {
        return size;
    }

    /** Клетки (строка, столбец) в рамке после поворота на rotation * 90 градусов по часовой стрелке. */
    public int[][] cells(int rotation) {
        int[][] result = new int[4][2];
        for (int i = 0; i < 4; i++) {
            int r = base[i][0];
            int c = base[i][1];
            for (int k = 0; k < ((rotation % 4) + 4) % 4; k++) {
                int nr = c;
                int nc = size - 1 - r;
                r = nr;
                c = nc;
            }
            result[i][0] = r;
            result[i][1] = c;
        }
        return result;
    }
}
