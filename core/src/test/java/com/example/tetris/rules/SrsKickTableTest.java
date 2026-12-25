package com.example.tetris.rules;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SrsKickTableTest {

    @Test
    void oPieceHasSingleZeroKick() {
        for (Rotation from : Rotation.values()) {
            for (Rotation to : Rotation.values()) {
                assertArrayEquals(new int[][]{{0, 0}}, SrsKickTable.kicks(PieceType.O, from, to));
            }
        }
    }

    @Test
    void jlstzHasFiveKicksForAllTransitions() {
        Rotation[] states = Rotation.values();
        for (PieceType type : new PieceType[]{PieceType.T, PieceType.J, PieceType.L, PieceType.S, PieceType.Z}) {
            for (Rotation from : states) {
                for (Rotation to : states) {
                    if (from == to) continue;
                    int[][] kicks = SrsKickTable.kicks(type, from, to);
                    assertEquals(5, kicks.length, type + " " + from + "->" + to);
                    assertArrayEquals(new int[]{0, 0}, kicks[0]);
                }
            }
        }
    }

    @Test
    void iPieceHasFiveKicksForAllTransitions() {
        for (Rotation from : Rotation.values()) {
            for (Rotation to : Rotation.values()) {
                if (from == to) continue;
                int[][] kicks = SrsKickTable.kicks(PieceType.I, from, to);
                assertEquals(5, kicks.length);
                assertArrayEquals(new int[]{0, 0}, kicks[0]);
            }
        }
    }

    @Test
    void fourRotationsReturnToOriginalStateForEveryPiece() {
        for (PieceType type : PieceType.values()) {
            Board board = new Board();
            Tetromino piece = Tetromino.spawn(type);
            piece.setPosition(4, 12);
            Rotation start = piece.getRotation();
            for (int i = 0; i < 4; i++) {
                assertTrue(tryRotate(board, piece, true), type + " rotação " + i);
            }
            assertEquals(start, piece.getRotation());
        }
    }

    @Test
    void wallKickAgainstRightWallForI() {
        Board board = new Board();
        Tetromino piece = new Tetromino(PieceType.I, Rotation.R, 7, 12);
        assertTrue(tryRotate(board, piece, true));
        assertFalse(board.collides(piece));
    }

    @Test
    void rotationBlockedWhenSurrounded() {
        Board board = new Board();
        for (int row = 10; row <= 16; row++) {
            for (int col = 0; col < Board.WIDTH; col++) {
                board.placeAt(row, col, Cell.J);
            }
        }
        Tetromino piece = new Tetromino(PieceType.T, Rotation.R0, 4, 12);
        assertFalse(tryRotate(board, piece, true));
    }

    private boolean tryRotate(Board board, Tetromino piece, boolean clockwise) {
        Rotation from = piece.getRotation();
        Rotation to = clockwise ? from.clockwise() : from.counterClockwise();
        for (int[] kick : SrsKickTable.kicks(piece.getType(), from, to)) {
            Tetromino candidate = piece.copy();
            candidate.setRotation(to);
            candidate.move(kick[0], kick[1]);
            if (!board.collides(candidate)) {
                piece.setRotation(candidate.getRotation());
                piece.setPosition(candidate.getX(), candidate.getY());
                return true;
            }
        }
        return false;
    }
}
