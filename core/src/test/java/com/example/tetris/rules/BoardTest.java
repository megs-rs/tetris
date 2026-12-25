package com.example.tetris.rules;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BoardTest {
    private Board board;

    @BeforeEach
    void setUp() {
        board = new Board();
    }

    @Test
    void emptyBoardHasNoCollisionForSpawn() {
        Tetromino t = Tetromino.spawn(PieceType.T);
        assertFalse(board.collides(t));
    }

    @Test
    void detectsLeftWallCollision() {
        Tetromino t = Tetromino.spawn(PieceType.I);
        t.setPosition(-2, 2);
        assertTrue(board.collides(t));
    }

    @Test
    void detectsRightWallCollision() {
        Tetromino t = Tetromino.spawn(PieceType.I);
        t.setPosition(8, 2);
        assertTrue(board.collides(t));
    }

    @Test
    void detectsFloorCollision() {
        Tetromino t = Tetromino.spawn(PieceType.O);
        t.setPosition(4, 23);
        assertTrue(board.collides(t));
    }

    @Test
    void detectsCollisionWithPlacedBlocks() {
        Tetromino o = Tetromino.spawn(PieceType.O);
        o.setPosition(4, 22);
        assertFalse(board.collides(o));
        board.place(o);

        Tetromino t = Tetromino.spawn(PieceType.T);
        t.setPosition(4, 21);
        // may or may not collide depending on shape; place directly on top
        Tetromino o2 = Tetromino.spawn(PieceType.O);
        o2.setPosition(4, 22);
        assertTrue(board.collides(o2));
    }

    @Test
    void placeAndGetCell() {
        Tetromino o = Tetromino.spawn(PieceType.O);
        o.setPosition(0, 22);
        board.place(o);
        assertEquals(Cell.O, board.get(22, 1));
        assertEquals(Cell.O, board.get(22, 2));
        assertEquals(Cell.O, board.get(23, 1));
        assertEquals(Cell.O, board.get(23, 2));
        assertEquals(Cell.EMPTY, board.get(22, 0));
    }

    @Test
    void clearSingleLine() {
        fillRow(23);
        assertEquals(1, board.clearFullLines());
        assertTrue(board.isRowEmpty(23));
    }

    @Test
    void clearMultipleLinesAndShiftDown() {
        // place a block above the lines to be cleared
        board.placeAt(20, 0, Cell.T);
        fillRow(22);
        fillRow(23);
        assertEquals(2, board.clearFullLines());
        // the block that was at row 20 should have moved down by 2
        assertEquals(Cell.T, board.get(22, 0));
        assertTrue(board.isRowEmpty(20));
        assertTrue(board.isRowEmpty(21));
    }

    @Test
    void clearFourLines() {
        fillRow(20);
        fillRow(21);
        fillRow(22);
        fillRow(23);
        assertEquals(4, board.clearFullLines());
        for (int r = 20; r < 24; r++) {
            assertTrue(board.isRowEmpty(r));
        }
    }

    @Test
    void highestOccupiedRowEmptyBoard() {
        assertEquals(-1, board.highestOccupiedRow());
    }

    @Test
    void highestOccupiedRowFindsTopmost() {
        board.placeAt(10, 5, Cell.I);
        board.placeAt(15, 2, Cell.J);
        assertEquals(10, board.highestOccupiedRow());
    }

    @Test
    void gameOverWhenSpawnBlocked() {
        Tetromino t = Tetromino.spawn(PieceType.T);
        board.place(t);
        Tetromino next = Tetromino.spawn(PieceType.T);
        assertTrue(board.isGameOverSpawnBlocked(next));
    }

    private void fillRow(int row) {
        for (int col = 0; col < Board.WIDTH; col++) {
            board.placeAt(row, col, Cell.I);
        }
    }
}
