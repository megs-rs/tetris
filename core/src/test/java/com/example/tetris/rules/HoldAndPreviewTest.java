package com.example.tetris.rules;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class HoldAndPreviewTest {

    @Test
    void previewHasFiveDistinctPiecesWithinSeven() {
        GameSession session = new GameSession(new Random(1));
        List<PieceType> preview = session.getPreview();
        assertEquals(5, preview.size());
        assertEquals(5, preview.stream().distinct().count());
    }

    @Test
    void holdStoresPieceAndSwapsOnSecondUse() {
        GameSession session = new GameSession(new Random(1));
        PieceType first = session.getCurrent().getType();
        assertNull(session.getHeld());
        assertFalse(session.isHoldUsed());

        assertTrue(session.tryHold());
        assertEquals(first, session.getHeld());
        assertTrue(session.isHoldUsed());
        assertFalse(session.tryHold());
        assertEquals(first, session.getHeld());

        session.hardDrop();
        PieceType afterDrop = session.getCurrent().getType();
        assertTrue(session.tryHold());
        assertEquals(afterDrop, session.getHeld());
        assertEquals(first, session.getCurrent().getType());
        assertEquals(Rotation.R0, session.getCurrent().getRotation());
    }

    @Test
    void hardDropUsesHoldAllowsNewHoldNextTurn() {
        GameSession session = new GameSession(new Random(3));
        assertTrue(session.tryHold());
        assertTrue(session.isHoldUsed());
        session.hardDrop();
        assertFalse(session.isHoldUsed());
        assertTrue(session.tryHold());
    }

    @Test
    void firstSevenActiveAndHeldPiecesAreFromSevenBag() {
        GameSession session = new GameSession(new Random(9));
        java.util.EnumSet<PieceType> seen = java.util.EnumSet.noneOf(PieceType.class);
        for (int i = 0; i < 7; i++) {
            seen.add(session.getCurrent().getType());
            session.hardDrop();
        }
        assertEquals(7, seen.size());
    }
}
