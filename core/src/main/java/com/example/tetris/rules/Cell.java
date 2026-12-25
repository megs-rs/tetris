package com.example.tetris.rules;

public enum Cell {
    EMPTY,
    I,
    O,
    T,
    S,
    Z,
    J,
    L;

    public static Cell fromPiece(PieceType type) {
        return switch (type) {
            case I -> I;
            case O -> O;
            case T -> T;
            case S -> S;
            case Z -> Z;
            case J -> J;
            case L -> L;
        };
    }

    public boolean isEmpty() {
        return this == EMPTY;
    }
}
