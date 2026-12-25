package com.example.tetris.rules;

public final class SrsKickTable {
    private SrsKickTable() {
    }

    public static int[][] kicks(PieceType type, Rotation from, Rotation to) {
        if (type == PieceType.O) {
            return new int[][]{{0, 0}};
        }
        if (type == PieceType.I) {
            return kicksI(from, to);
        }
        return kicksJLSTZ(from, to);
    }

    private static int[][] kicksJLSTZ(Rotation from, Rotation to) {
        if (from == Rotation.R0 && to == Rotation.R) return convert(new int[][]{{0, 0}, {-1, 0}, {-1, 1}, {0, -2}, {-1, -2}});
        if (from == Rotation.R && to == Rotation.R0) return convert(new int[][]{{0, 0}, {1, 0}, {1, -1}, {0, 2}, {1, 2}});
        if (from == Rotation.R && to == Rotation.R2) return convert(new int[][]{{0, 0}, {1, 0}, {1, -1}, {0, 2}, {1, 2}});
        if (from == Rotation.R2 && to == Rotation.R) return convert(new int[][]{{0, 0}, {-1, 0}, {-1, 1}, {0, -2}, {-1, -2}});
        if (from == Rotation.R2 && to == Rotation.L) return convert(new int[][]{{0, 0}, {1, 0}, {1, 1}, {0, -2}, {1, -2}});
        if (from == Rotation.L && to == Rotation.R2) return convert(new int[][]{{0, 0}, {-1, 0}, {-1, -1}, {0, 2}, {-1, 2}});
        if (from == Rotation.L && to == Rotation.R0) return convert(new int[][]{{0, 0}, {-1, 0}, {-1, -1}, {0, 2}, {-1, 2}});
        if (from == Rotation.R0 && to == Rotation.L) return convert(new int[][]{{0, 0}, {1, 0}, {1, 1}, {0, -2}, {1, -2}});
        if (is180(from, to)) return convert(new int[][]{{0, 0}, {0, -1}, {1, -1}, {-1, -1}, {0, 1}});
        return new int[][]{{0, 0}};
    }

    private static int[][] kicksI(Rotation from, Rotation to) {
        if (from == Rotation.R0 && to == Rotation.R) return convert(new int[][]{{0, 0}, {-2, 0}, {1, 0}, {-2, -1}, {1, 2}});
        if (from == Rotation.R && to == Rotation.R0) return convert(new int[][]{{0, 0}, {2, 0}, {-1, 0}, {2, 1}, {-1, -2}});
        if (from == Rotation.R && to == Rotation.R2) return convert(new int[][]{{0, 0}, {-1, 0}, {2, 0}, {-1, 2}, {2, -1}});
        if (from == Rotation.R2 && to == Rotation.R) return convert(new int[][]{{0, 0}, {1, 0}, {-2, 0}, {1, -2}, {-2, 1}});
        if (from == Rotation.R2 && to == Rotation.L) return convert(new int[][]{{0, 0}, {2, 0}, {-1, 0}, {2, 1}, {-1, -2}});
        if (from == Rotation.L && to == Rotation.R2) return convert(new int[][]{{0, 0}, {-2, 0}, {1, 0}, {-2, -1}, {1, 2}});
        if (from == Rotation.L && to == Rotation.R0) return convert(new int[][]{{0, 0}, {1, 0}, {-2, 0}, {1, -2}, {-2, 1}});
        if (from == Rotation.R0 && to == Rotation.L) return convert(new int[][]{{0, 0}, {-1, 0}, {2, 0}, {-1, 2}, {2, -1}});
        if (is180(from, to)) return convert(new int[][]{{0, 0}, {-1, 0}, {2, 0}, {-1, -1}, {2, 2}});
        return new int[][]{{0, 0}};
    }

    private static boolean is180(Rotation from, Rotation to) {
        return (from == Rotation.R0 && to == Rotation.R2) || (from == Rotation.R2 && to == Rotation.R0)
                || (from == Rotation.R && to == Rotation.L) || (from == Rotation.L && to == Rotation.R);
    }

    private static int[][] convert(int[][] kicksUpPositive) {
        int[][] out = new int[kicksUpPositive.length][2];
        for (int i = 0; i < kicksUpPositive.length; i++) {
            out[i][0] = kicksUpPositive[i][0];
            out[i][1] = -kicksUpPositive[i][1];
        }
        return out;
    }
}
