package com.example.tetris.view.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.example.tetris.TetrisGame;

public class MenuScreen extends ScreenAdapter {
    public static final float WORLD_WIDTH = 560f;
    public static final float WORLD_HEIGHT = 720f;

    private final TetrisGame game;
    private final OrthographicCamera camera;
    private final Viewport viewport;

    public MenuScreen(TetrisGame game) {
        this.game = game;
        this.camera = new OrthographicCamera();
        this.viewport = new FitViewport(WORLD_WIDTH, WORLD_HEIGHT, camera);
        this.camera.position.set(WORLD_WIDTH / 2f, WORLD_HEIGHT / 2f, 0f);
        this.camera.update();
    }

    @Override
    public void render(float delta) {
        handleInput();

        Gdx.gl.glClearColor(0.06f, 0.06f, 0.09f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        camera.update();
        game.getBatch().setProjectionMatrix(camera.combined);

        game.getBatch().begin();
        game.getFont().setColor(Color.WHITE);
        game.getFont().getData().setScale(4f);
        game.getFont().draw(game.getBatch(), "TETRIS", 150f, 470f);
        game.getFont().getData().setScale(1.8f);
        game.getFont().draw(game.getBatch(), "ENTER: jogar", 185f, 360f);
        game.getFont().draw(game.getBatch(), "ESC: sair", 210f, 300f);
        game.getBatch().end();
    }

    private void handleInput() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER) || Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            game.setScreen(new GameScreen(game));
            return;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            Gdx.app.exit();
        }
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }
}
