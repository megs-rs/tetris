package com.example.tetris.game;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class EventBus {
    private final List<Consumer<GameEvent>> listeners = new ArrayList<>();

    public void subscribe(Consumer<GameEvent> listener) {
        listeners.add(listener);
    }

    public void emit(GameEvent event) {
        for (Consumer<GameEvent> listener : listeners) {
            listener.accept(event);
        }
    }
}
