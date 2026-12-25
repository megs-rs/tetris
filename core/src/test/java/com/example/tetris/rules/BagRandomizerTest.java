package com.example.tetris.rules;

import org.junit.jupiter.api.Test;

import java.util.EnumSet;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class BagRandomizerTest {

    @Test
    void sevenConsecutivePiecesContainEveryTypeOnce() {
        BagRandomizer bag = new BagRandomizer(new Random(42));
        for (int cycle = 0; cycle < 50; cycle++) {
            Set<PieceType> seen = EnumSet.noneOf(PieceType.class);
            for (int i = 0; i < 7; i++) {
                assertTrue(seen.add(bag.next()), "peça repetida dentro do ciclo " + cycle);
            }
            assertEquals(EnumSet.allOf(PieceType.class), seen);
        }
    }

    @Test
    void sameSeedProducesSameSequence() {
        BagRandomizer a = new BagRandomizer(new Random(7));
        BagRandomizer b = new BagRandomizer(new Random(7));
        for (int i = 0; i < 30; i++) {
            assertEquals(a.next(), b.next());
        }
    }
}
