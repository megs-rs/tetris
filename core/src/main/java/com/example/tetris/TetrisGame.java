package com.example.tetris;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.example.tetris.game.GameState;
import com.example.tetris.view.screens.GameScreen;
import com.example.tetris.view.screens.MenuScreen;

public class TetrisGame extends Game {
    private SpriteBatch batch;
    private BitmapFont font;

    @Override
    public void create() {
        batch = new SpriteBatch();
        font = new BitmapFont();
        setScreen(new MenuScreen(this));
    }

    public SpriteBatch getBatch() {
        return batch;
    }

    public BitmapFont getFont() {
        return font;
    }

    @Override
    public void pause() {
        super.pause();
        if (getScreen() instanceof GameScreen gameScreen
                && gameScreen.getController().getState() == GameState.PLAYING) {
            gameScreen.getController().pause();
        }
    }

    @Override
    public void dispose() {
        if (getScreen() != null) {
            getScreen().dispose();
        }
        if (batch != null) {
            batch.dispose();
        }
        if (font != null) {
            font.dispose();
        }
    }
}
