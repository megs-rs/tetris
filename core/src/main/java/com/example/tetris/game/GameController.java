package com.example.tetris.game;

import com.example.tetris.rules.GameSession;
import com.example.tetris.rules.Scoring;
import com.example.tetris.rules.Tetromino;

import java.util.Random;

public class GameController {
    public static final float FIXED_STEP = 1f / 60f;
    public static final float DAS_SECONDS = 0.15f;
    public static final float ARR_SECONDS = 0.04f;
    public static final float LOCK_DELAY_SECONDS = 0.5f;
    public static final int MAX_LOCK_RESETS = 15;

    private final GameSession session;
    private final EventBus events;
    private GameState state;
    private float accumulator;
    private float gravityTimer;
    private float lockTimer;
    private int lockResets;
    private boolean grounded;
    private int horizontalDirection;
    private float horizontalTimer;
    private boolean horizontalRepeating;
    private boolean softDrop;

    public GameController() {
        this(new Random(), new EventBus());
    }

    public GameController(Random random, EventBus events) {
        this.session = new GameSession(random);
        this.events = events;
        this.state = GameState.PLAYING;
    }

    public GameSession getSession() {
        return session;
    }

    public EventBus getEvents() {
        return events;
    }

    public GameState getState() {
        return state;
    }

    public void pause() {
        if (state == GameState.PLAYING) {
            state = GameState.PAUSED;
        }
    }

    public void resume() {
        if (state == GameState.PAUSED) {
            state = GameState.PLAYING;
        }
    }

    public void setHorizontalDirection(int direction) {
        if (direction != horizontalDirection) {
            this.horizontalDirection = direction;
            horizontalTimer = 0f;
            horizontalRepeating = false;
            if (direction != 0 && session.tryMove(direction, 0)) {
                onPieceAdjusted();
                events.emit(GameEvent.MOVE);
            }
        }
    }

    public void setSoftDrop(boolean enabled) {
        this.softDrop = enabled;
    }

    public void rotateClockwise() {
        if (isActive() && session.tryRotateClockwise()) {
            onPieceAdjusted();
            events.emit(GameEvent.ROTATE);
        }
    }

    public void rotateCounterClockwise() {
        if (isActive() && session.tryRotateCounterClockwise()) {
            onPieceAdjusted();
            events.emit(GameEvent.ROTATE);
        }
    }

    public void hold() {
        if (isActive() && session.tryHold()) {
            resetLockState();
            events.emit(GameEvent.HOLD);
        }
    }

    public void hardDrop() {
        if (!isActive()) return;
        session.hardDrop();
        events.emit(GameEvent.HARD_DROP);
        onPieceLocked();
    }

    private void onPieceLocked() {
        events.emit(GameEvent.LOCK);
        Scoring.LockResult result = session.getLastLockResult();
        if (result != null) {
            if (result.tSpin()) {
                events.emit(GameEvent.T_SPIN);
            }
            if (result.clearedLines() > 0) {
                events.emit(GameEvent.LINE_CLEAR);
            }
        }
        resetLockState();
        checkGameOver();
    }

    public void update(float delta) {
        if (!isActive()) return;
        accumulator += Math.min(delta, 0.1f);
        while (accumulator >= FIXED_STEP) {
            accumulator -= FIXED_STEP;
            step(FIXED_STEP);
        }
    }

    private void step(float dt) {
        updateHorizontal(dt);
        updateGravityAndLock(dt);
    }

    private void updateHorizontal(float dt) {
        if (horizontalDirection == 0) return;
        horizontalTimer += dt;
        float rate = horizontalRepeating ? ARR_SECONDS : DAS_SECONDS;
        while (horizontalTimer >= rate) {
            horizontalTimer -= rate;
            if (!horizontalRepeating) {
                horizontalRepeating = true;
                rate = ARR_SECONDS;
            }
            if (session.tryMove(horizontalDirection, 0)) {
                onPieceAdjusted();
                events.emit(GameEvent.MOVE);
            }
        }
    }

    private void updateGravityAndLock(float dt) {
        float interval = gravityInterval() / (softDrop ? 10f : 1f);
        gravityTimer += dt;
        while (gravityTimer >= interval) {
            gravityTimer -= interval;
            if (session.tryMove(0, 1)) {
                if (softDrop) {
                    session.softDropCells(1);
                    events.emit(GameEvent.SOFT_DROP);
                }
                grounded = false;
                lockTimer = 0f;
                lockResets = 0;
            } else {
                grounded = true;
                gravityTimer = 0f;
                break;
            }
        }
        if (!grounded && !session.canMove(0, 1)) {
            grounded = true;
            gravityTimer = 0f;
        }
        if (grounded) {
            lockTimer += dt;
            if (lockTimer >= LOCK_DELAY_SECONDS) {
                lockPiece();
            }
        }
    }

    private void lockPiece() {
        session.hardDrop();
        onPieceLocked();
    }

    private void onPieceAdjusted() {
        if (grounded && lockResets < MAX_LOCK_RESETS) {
            lockResets++;
            lockTimer = 0f;
        }
    }

    private void resetLockState() {
        grounded = false;
        lockTimer = 0f;
        lockResets = 0;
        gravityTimer = 0f;
    }

    private void checkGameOver() {
        if (session.isGameOver()) {
            state = GameState.GAME_OVER;
            events.emit(GameEvent.GAME_OVER);
        }
    }

    private boolean isActive() {
        return state == GameState.PLAYING && !session.isGameOver();
    }

    public float gravityInterval() {
        int level = session.getScoring().getLevel();
        return (float) Math.max(1f / 60f, Math.pow(0.8 - (level - 1) * 0.007, level - 1));
    }

    public Tetromino getGhost() {
        Tetromino current = session.getCurrent();
        if (current == null || session.isGameOver()) return null;
        Tetromino ghost = current.copy();
        while (true) {
            Tetromino next = ghost.copy();
            next.move(0, 1);
            if (session.getBoard().collides(next)) {
                break;
            }
            ghost = next;
        }
        return ghost;
    }
}
