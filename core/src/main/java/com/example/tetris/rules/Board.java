package com.example.tetris.rules;

public class Board {
    public static final int WIDTH = 10;
    public static final int HEIGHT = 24;
    public static final int VISIBLE_HEIGHT = 20;
    public static final int HIDDEN_ROWS = HEIGHT - VISIBLE_HEIGHT;

    private final Cell[][] cells;

    public Board() {
        this.cells = new Cell[HEIGHT][WIDTH];
        clear();
    }

    public void clear() {
        for (int row = 0; row < HEIGHT; row++) {
            for (int col = 0; col < WIDTH; col++) {
                cells[row][col] = Cell.EMPTY;
            }
        }
    }

    public Cell get(int row, int col) {
        if (row < 0 || row >= HEIGHT || col < 0 || col >= WIDTH) {
            return null;
        }
        return cells[row][col];
    }

    public boolean isInside(int row, int col) {
        return row >= 0 && row < HEIGHT && col >= 0 && col < WIDTH;
    }

    public boolean collides(Tetromino piece) {
        int[][] mask = ShapeCatalog.mask(piece.getType(), piece.getRotation());
        for (int mr = 0; mr < mask.length; mr++) {
            for (int mc = 0; mc < mask[mr].length; mc++) {
                if (mask[mr][mc] == 0) {
                    continue;
                }
                int row = piece.getY() + mr;
                int col = piece.getX() + mc;
                if (col < 0 || col >= WIDTH || row < 0 || row >= HEIGHT) {
                    return true;
                }
                if (!cells[row][col].isEmpty()) {
                    return true;
                }
            }
        }
        return false;
    }

    public void place(Tetromino piece) {
        int[][] mask = ShapeCatalog.mask(piece.getType(), piece.getRotation());
        Cell cell = Cell.fromPiece(piece.getType());
        for (int mr = 0; mr < mask.length; mr++) {
            for (int mc = 0; mc < mask[mr].length; mc++) {
                if (mask[mr][mc] == 0) {
                    continue;
                }
                int row = piece.getY() + mr;
                int col = piece.getX() + mc;
                if (row >= 0 && row < HEIGHT && col >= 0 && col < WIDTH) {
                    cells[row][col] = cell;
                }
            }
        }
    }

    public int clearFullLines() {
        int cleared = 0;
        for (int row = HEIGHT - 1; row >= 0; row--) {
            if (isRowFull(row)) {
                removeRow(row);
                cleared++;
                row++;
            }
        }
        return cleared;
    }

    private boolean isRowFull(int row) {
        for (int col = 0; col < WIDTH; col++) {
            if (cells[row][col].isEmpty()) {
                return false;
            }
        }
        return true;
    }

    private void removeRow(int rowToRemove) {
        for (int row = rowToRemove; row > 0; row--) {
            System.arraycopy(cells[row - 1], 0, cells[row], 0, WIDTH);
        }
        for (int col = 0; col < WIDTH; col++) {
            cells[0][col] = Cell.EMPTY;
        }
    }

    public boolean isRowEmpty(int row) {
        for (int col = 0; col < WIDTH; col++) {
            if (!cells[row][col].isEmpty()) {
                return false;
            }
        }
        return true;
    }

    public int highestOccupiedRow() {
        for (int row = 0; row < HEIGHT; row++) {
            if (!isRowEmpty(row)) {
                return row;
            }
        }
        return -1;
    }

    public boolean isGameOverSpawnBlocked(Tetromino piece) {
        return collides(piece);
    }

    public boolean hasBlockInHiddenRows() {
        for (int row = 0; row < HIDDEN_ROWS; row++) {
            if (!isRowEmpty(row)) {
                return true;
            }
        }
        return false;
    }

    public boolean isCompleteEmpty() {
        for (int row = 0; row < HEIGHT; row++) {
            if (!isRowEmpty(row)) {
                return false;
            }
        }
        return true;
    }

    public void placeAt(int row, int col, Cell cell) {
        if (row >= 0 && row < HEIGHT && col >= 0 && col < WIDTH) {
            cells[row][col] = cell;
        }
    }
}
