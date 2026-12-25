package com.example.tetris.rules;

import java.util.Random;

public class GameSession {
    private final Board board;
    private final Random random;
    private Tetromino current;
    private boolean gameOver;

    public GameSession() {
        this(new Random());
    }

    public GameSession(Random random) {
        this.board = new Board();
        this.random = random;
        this.gameOver = false;
        spawnNext();
    }

    public Board getBoard() {
        return board;
    }

    public Tetromino getCurrent() {
        return current;
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public void spawnNext() {
        PieceType type = PieceType.values()[random.nextInt(PieceType.values().length)];
        current = Tetromino.spawn(type);
        if (board.collides(current)) {
            gameOver = true;
        }
    }

    public boolean tryMove(int dx, int dy) {
        if (gameOver || current == null) {
            return false;
        }
        Tetromino moved = current.copy();
        moved.move(dx, dy);
        if (board.collides(moved)) {
            return false;
        }
        current = moved;
        return true;
    }

    public boolean tryRotateClockwise() {
        return tryRotate(true);
    }

    public boolean tryRotateCounterClockwise() {
        return tryRotate(false);
    }

    private boolean tryRotate(boolean clockwise) {
        if (gameOver || current == null) {
            return false;
        }
        Rotation from = current.getRotation();
        Rotation to = clockwise ? from.clockwise() : from.counterClockwise();
        int[][] kicks = SrsKickTable.kicks(current.getType(), from, to);
        for (int[] kick : kicks) {
            Tetromino rotated = current.copy();
            rotated.setRotation(to);
            rotated.move(kick[0], kick[1]);
            if (!board.collides(rotated)) {
                current = rotated;
                return true;
            }
        }
        return false;
    }

    public boolean tickGravity() {
        if (gameOver || current == null) {
            return false;
        }
        if (!tryMove(0, 1)) {
            lockCurrent();
            return false;
        }
        return true;
    }

    public void hardDrop() {
        if (gameOver || current == null) {
            return;
        }
        while (tryMove(0, 1)) {
            // keep dropping
        }
        lockCurrent();
    }

    private void lockCurrent() {
        board.place(current);
        board.clearFullLines();
        spawnNext();
    }
}
