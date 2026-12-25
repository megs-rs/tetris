package com.example.tetris.rules;

public final class ShapeCatalog {
    private ShapeCatalog() {
    }

    public static int[][] mask(PieceType type, Rotation rotation) {
        return switch (type) {
            case I -> rotateMask(new int[][]{
                    {0, 0, 0, 0},
                    {1, 1, 1, 1},
                    {0, 0, 0, 0},
                    {0, 0, 0, 0}
            }, rotation);
            case O -> new int[][]{
                    {0, 1, 1, 0},
                    {0, 1, 1, 0},
                    {0, 0, 0, 0},
                    {0, 0, 0, 0}
            };
            case T -> rotateMask(new int[][]{
                    {0, 1, 0, 0},
                    {1, 1, 1, 0},
                    {0, 0, 0, 0},
                    {0, 0, 0, 0}
            }, rotation);
            case S -> rotateMask(new int[][]{
                    {0, 1, 1, 0},
                    {1, 1, 0, 0},
                    {0, 0, 0, 0},
                    {0, 0, 0, 0}
            }, rotation);
            case Z -> rotateMask(new int[][]{
                    {1, 1, 0, 0},
                    {0, 1, 1, 0},
                    {0, 0, 0, 0},
                    {0, 0, 0, 0}
            }, rotation);
            case J -> rotateMask(new int[][]{
                    {1, 0, 0, 0},
                    {1, 1, 1, 0},
                    {0, 0, 0, 0},
                    {0, 0, 0, 0}
            }, rotation);
            case L -> rotateMask(new int[][]{
                    {0, 0, 1, 0},
                    {1, 1, 1, 0},
                    {0, 0, 0, 0},
                    {0, 0, 0, 0}
            }, rotation);
        };
    }

    private static int[][] rotateMask(int[][] base, Rotation rotation) {
        int[][] result = copy(base);
        int times = switch (rotation) {
            case R0 -> 0;
            case R -> 1;
            case R2 -> 2;
            case L -> 3;
        };
        for (int i = 0; i < times; i++) {
            result = rotateClockwise(result);
        }
        return result;
    }

    private static int[][] rotateClockwise(int[][] m) {
        int size = 4;
        int[][] out = new int[size][size];
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                out[x][size - 1 - y] = m[y][x];
            }
        }
        return out;
    }

    private static int[][] copy(int[][] m) {
        int[][] out = new int[m.length][m[0].length];
        for (int y = 0; y < m.length; y++) {
            System.arraycopy(m[y], 0, out[y], 0, m[y].length);
        }
        return out;
    }
}
