package com.example.tetris.rules;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Random;

public class GameSession {
    public static final int PREVIEW_COUNT = 5;

    private final Board board;
    private final BagRandomizer bag;
    private final Deque<PieceType> preview = new ArrayDeque<>();
    private Tetromino current;
    private PieceType held;
    private boolean holdUsed;
    private boolean gameOver;

    public GameSession() {
        this(new Random());
    }

    public GameSession(Random random) {
        this.board = new Board();
        this.bag = new BagRandomizer(random);
        this.gameOver = false;
        this.held = null;
        this.holdUsed = false;
        fillPreview();
        spawnNext();
    }

    public Board getBoard() {
        return board;
    }

    public Tetromino getCurrent() {
        return current;
    }

    public List<PieceType> getPreview() {
        return new ArrayList<>(preview);
    }

    public PieceType getHeld() {
        return held;
    }

    public boolean isHoldUsed() {
        return holdUsed;
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public boolean tryHold() {
        if (gameOver || holdUsed || current == null) {
            return false;
        }
        PieceType active = current.getType();
        if (held == null) {
            held = active;
            spawnNext();
        } else {
            PieceType swap = held;
            held = active;
            current = Tetromino.spawn(swap);
            if (board.collides(current)) {
                gameOver = true;
            }
        }
        holdUsed = true;
        return true;
    }

    public void spawnNext() {
        if (preview.isEmpty()) {
            fillPreview();
        }
        current = Tetromino.spawn(preview.removeFirst());
        fillPreview();
        holdUsed = false;
        if (board.collides(current)) {
            gameOver = true;
        }
    }

    private void fillPreview() {
        while (preview.size() < PREVIEW_COUNT) {
            preview.addLast(bag.next());
        }
    }

    public boolean canMove(int dx, int dy) {
        if (gameOver || current == null) {
            return false;
        }
        Tetromino moved = current.copy();
        moved.move(dx, dy);
        return !board.collides(moved);
    }

    public boolean tryMove(int dx, int dy) {
        if (!canMove(dx, dy)) {
            return false;
        }
        current.move(dx, dy);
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
