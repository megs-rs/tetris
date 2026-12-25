package com.example.tetris.rules;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ScoringTest {

    @Test
    void linePointsFollowGuideline() {
        assertEquals(100, Scoring.basePoints(1, false, 1));
        assertEquals(300, Scoring.basePoints(2, false, 1));
        assertEquals(500, Scoring.basePoints(3, false, 1));
        assertEquals(800, Scoring.basePoints(4, false, 1));
        assertEquals(200, Scoring.basePoints(1, false, 2));
    }

    @Test
    void tSpinPoints() {
        assertEquals(800, Scoring.basePoints(1, true, 1));
        assertEquals(1200, Scoring.basePoints(2, true, 1));
        assertEquals(1600, Scoring.basePoints(3, true, 1));
    }

    @Test
    void levelIncreasesEveryTenLines() {
        Scoring scoring = new Scoring();
        for (int i = 0; i < 10; i++) {
            scoring.registerLock(new Scoring.LockResult(1, false, false, 0, scoring.getLevel()));
        }
        assertEquals(10, scoring.getTotalLines());
        assertEquals(2, scoring.getLevel());
    }

    @Test
    void comboAndBackToBackApply() {
        Scoring scoring = new Scoring();
        int first = scoring.registerLock(new Scoring.LockResult(4, false, false, 0, scoring.getLevel()));
        assertEquals(800, first);
        int second = scoring.registerLock(new Scoring.LockResult(4, false, false, 0, scoring.getLevel()));
        assertEquals(1200 + 50, second);
    }

    @Test
    void perfectClearBonus() {
        Scoring scoring = new Scoring();
        int points = scoring.registerLock(new Scoring.LockResult(1, false, true, 0, scoring.getLevel()));
        assertEquals(100 + 800, points);
    }

    @Test
    void dropPoints() {
        Scoring scoring = new Scoring();
        assertEquals(5, scoring.addDropPoints(5, false));
        assertEquals(10, scoring.addDropPoints(5, true));
        assertEquals(15, scoring.getScore());
    }

    @Test
    void tSpinDetectedWithThreeCornersAndLastRotation() throws Exception {
        GameSession session = new GameSession(new java.util.Random(0));
        Board board = session.getBoard();
        board.placeAt(10, 3, Cell.I);
        board.placeAt(10, 5, Cell.I);
        board.placeAt(12, 3, Cell.I);
        Tetromino t = new Tetromino(PieceType.T, Rotation.R0, 3, 10);
        assertFalse(board.collides(t));

        var current = GameSession.class.getDeclaredField("current");
        current.setAccessible(true);
        current.set(session, t);
        var rotated = GameSession.class.getDeclaredField("lastActionWasRotation");
        rotated.setAccessible(true);
        rotated.setBoolean(session, true);

        assertTrue(session.detectTSpin());
        rotated.setBoolean(session, false);
        assertFalse(session.detectTSpin());
    }
}
