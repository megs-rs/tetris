package com.example.tetris.rules;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class BagRandomizer {
    private final Random random;
    private final List<PieceType> bag = new ArrayList<>();

    public BagRandomizer() {
        this(new Random());
    }

    public BagRandomizer(Random random) {
        this.random = random;
    }

    public PieceType next() {
        if (bag.isEmpty()) {
            refill();
        }
        return bag.remove(bag.size() - 1);
    }

    private void refill() {
        bag.clear();
        for (PieceType type : PieceType.values()) {
            bag.add(type);
        }
        Collections.shuffle(bag, random);
    }
}
