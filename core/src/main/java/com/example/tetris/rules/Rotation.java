package com.example.tetris.rules;

public enum Rotation {
    R0,
    R,
    R2,
    L;

    public Rotation clockwise() {
        return switch (this) {
            case R0 -> R;
            case R -> R2;
            case R2 -> L;
            case L -> R0;
        };
    }

    public Rotation counterClockwise() {
        return switch (this) {
            case R0 -> L;
            case L -> R2;
            case R2 -> R;
            case R -> R0;
        };
    }
}
