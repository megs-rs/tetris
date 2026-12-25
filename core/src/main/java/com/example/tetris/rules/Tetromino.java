package com.example.tetris.rules;

public class Tetromino {
    private final PieceType type;
    private Rotation rotation;
    private int x;
    private int y;

    public Tetromino(PieceType type, Rotation rotation, int x, int y) {
        this.type = type;
        this.rotation = rotation;
        this.x = x;
        this.y = y;
    }

    public static Tetromino spawn(PieceType type) {
        int spawnX = (type == PieceType.O) ? 4 : 3;
        int spawnY = 2;
        return new Tetromino(type, Rotation.R0, spawnX, spawnY);
    }

    public PieceType getType() {
        return type;
    }

    public Rotation getRotation() {
        return rotation;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public void setRotation(Rotation rotation) {
        this.rotation = rotation;
    }

    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public Tetromino copy() {
        return new Tetromino(type, rotation, x, y);
    }

    public void move(int dx, int dy) {
        this.x += dx;
        this.y += dy;
    }
}
