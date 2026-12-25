package com.example.tetris.rules;

import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class GameSessionTest {

    @Test
    void spawnsCurrentPieceOnNewGame() {
        GameSession session = new GameSession(new Random(0));
        assertNotNull(session.getCurrent());
        assertFalse(session.isGameOver());
    }

    @Test
    void moveLeftAndRightWithinBounds() {
        GameSession session = new GameSession(new Random(0));
        int startX = session.getCurrent().getX();
        assertTrue(session.tryMove(-1, 0));
        assertEquals(startX - 1, session.getCurrent().getX());
        assertTrue(session.tryMove(1, 0));
        assertEquals(startX, session.getCurrent().getX());
    }

    @Test
    void gravityLocksPieceAndSpawnsNext() {
        GameSession session = new GameSession(new Random(0));
        Tetromino first = session.getCurrent();
        int startY = first.getY();
        int guard = 0;
        while (session.getBoard().highestOccupiedRow() == -1 && guard < 200) {
            session.tickGravity();
            guard++;
        }
        assertTrue(guard >= 2);
        assertTrue(session.getBoard().highestOccupiedRow() >= 0);
    }
}
