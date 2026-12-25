package com.example.tetris.game;

import com.example.tetris.rules.Board;
import com.example.tetris.rules.Tetromino;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class GameControllerTest {

    @Test
    void fixedStepGravityLocksPieceAfterLanding() {
        GameController controller = new GameController(new Random(0), new EventBus());
        List<GameEvent> events = new ArrayList<>();
        controller.getEvents().subscribe(events::add);
        for (int i = 0; i < 1500; i++) {
            controller.update(GameController.FIXED_STEP);
        }
        assertTrue(events.contains(GameEvent.LOCK));
    }

    @Test
    void gravityMovesOneRowPerSecondNotEveryFrame() {
        GameController controller = new GameController(new Random(0), new EventBus());
        int startY = controller.getSession().getCurrent().getY();
        for (int i = 0; i < 30; i++) {
            controller.update(GameController.FIXED_STEP);
        }
        assertEquals(startY, controller.getSession().getCurrent().getY());
        for (int i = 0; i < 35; i++) {
            controller.update(GameController.FIXED_STEP);
        }
        assertEquals(startY + 1, controller.getSession().getCurrent().getY());
    }

    @Test
    void lockDelayPreventsImmediateLockOnGround() {
        GameController c2 = new GameController(new Random(0), new EventBus());
        List<GameEvent> events = new ArrayList<>();
        c2.getEvents().subscribe(events::add);
        int startY = c2.getSession().getCurrent().getY();
        int guard = 0;
        while (!events.contains(GameEvent.LOCK) && guard < 2000) {
            c2.update(GameController.FIXED_STEP);
            guard++;
        }
        assertTrue(events.contains(GameEvent.LOCK));
        assertFalse(events.contains(GameEvent.HARD_DROP));
        assertTrue(c2.getSession().getBoard().get(Board.HEIGHT - 1, 3) != null
                || c2.getSession().getBoard().get(Board.HEIGHT - 1, 4) != null);
    }

    @Test
    void horizontalTapMovesImmediatelyWithoutWaitingForDas() {
        GameController controller = new GameController(new Random(0), new EventBus());
        int startX = controller.getSession().getCurrent().getX();
        controller.setHorizontalDirection(-1);
        assertEquals(startX - 1, controller.getSession().getCurrent().getX());
        controller.setHorizontalDirection(0);
        assertEquals(startX - 1, controller.getSession().getCurrent().getX());
    }

    @Test
    void dasAndArrRepeatHorizontalMovement() {
        GameController controller = new GameController(new Random(0), new EventBus());
        controller.setHorizontalDirection(-1);
        int startX = controller.getSession().getCurrent().getX();
        for (int i = 0; i < 30; i++) {
            controller.update(GameController.FIXED_STEP);
        }
        assertTrue(controller.getSession().getCurrent().getX() < startX - 1);
    }

    @Test
    void pauseStopsSimulationAndResumeRestarts() {
        GameController controller = new GameController(new Random(0), new EventBus());
        Tetromino current = controller.getSession().getCurrent();
        controller.pause();
        assertEquals(GameState.PAUSED, controller.getState());
        for (int i = 0; i < 300; i++) {
            controller.update(GameController.FIXED_STEP);
        }
        assertSame(current, controller.getSession().getCurrent());
        controller.resume();
        assertEquals(GameState.PLAYING, controller.getState());
    }

    @Test
    void ghostIsBelowCurrentPiece() {
        GameController controller = new GameController(new Random(0), new EventBus());
        Tetromino ghost = controller.getGhost();
        assertNotNull(ghost);
        assertTrue(ghost.getY() > controller.getSession().getCurrent().getY());
        assertFalse(controller.getSession().getBoard().collides(ghost));
        Tetromino below = ghost.copy();
        below.move(0, 1);
        assertTrue(controller.getSession().getBoard().collides(below));
    }

    @Test
    void hardDropEmitsEvent() {
        GameController controller = new GameController(new Random(0), new EventBus());
        List<GameEvent> events = new ArrayList<>();
        controller.getEvents().subscribe(events::add);
        controller.hardDrop();
        assertTrue(events.contains(GameEvent.HARD_DROP));
    }
}
