package com.example.tetris.game;

import com.example.tetris.rules.GameSession;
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
        if (!grounded && !session.tryMove(0, 1)) {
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
        events.emit(GameEvent.LOCK);
        resetLockState();
        checkGameOver();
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
        return 1.0f;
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
