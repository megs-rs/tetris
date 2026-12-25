package com.example.tetris.view.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.example.tetris.TetrisGame;
import com.example.tetris.rules.Board;
import com.example.tetris.rules.Cell;
import com.example.tetris.rules.GameSession;
import com.example.tetris.rules.PieceType;
import com.example.tetris.rules.Rotation;
import com.example.tetris.rules.ShapeCatalog;
import com.example.tetris.rules.Tetromino;

public class GameScreen extends ScreenAdapter {
    public static final float WORLD_WIDTH = 560f;
    public static final float WORLD_HEIGHT = 720f;
    private static final float CELL = 30f;
    private static final float BOARD_W = Board.WIDTH * CELL;
    private static final float BOARD_H = Board.VISIBLE_HEIGHT * CELL;
    private static final float BOARD_X = 130f;
    private static final float BOARD_Y = 40f;
    private static final float SIDE_LEFT = BOARD_X;
    private static final float SIDE_RIGHT = WORLD_WIDTH - (BOARD_X + BOARD_W);
    private static final float GRAVITY_SECONDS = 1.0f;
    private static final float DAS_SECONDS = 0.15f;
    private static final float ARR_SECONDS = 0.04f;

    private final TetrisGame game;
    private final OrthographicCamera camera;
    private final Viewport viewport;
    private final ShapeRenderer shapes;
    private final GameSession session;
    private float gravityTimer;
    private int horizontalDirection;
    private float horizontalTimer;
    private boolean horizontalRepeating;

    public GameScreen(TetrisGame game) {
        this.game = game;
        this.camera = new OrthographicCamera();
        this.viewport = new FitViewport(WORLD_WIDTH, WORLD_HEIGHT, camera);
        this.camera.position.set(WORLD_WIDTH / 2f, WORLD_HEIGHT / 2f, 0f);
        this.camera.update();
        this.shapes = new ShapeRenderer();
        this.session = new GameSession();
        this.gravityTimer = 0f;
        this.horizontalDirection = 0;
        this.horizontalTimer = 0f;
        this.horizontalRepeating = false;
    }

    @Override
    public void render(float delta) {
        handleInput(delta);

        Gdx.gl.glClearColor(0.06f, 0.06f, 0.09f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        camera.update();
        shapes.setProjectionMatrix(camera.combined);

        drawPanels();
        drawBoardBackground();
        drawPlacedBlocks();
        drawCurrentPiece();
        drawGrid();
        drawSidePieces();
        drawHud();
    }

    private void handleInput(float delta) {
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.setScreen(new MenuScreen(game));
            return;
        }
        if (session.isGameOver()) {
            if (Gdx.input.isKeyJustPressed(Input.Keys.R) || Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
                game.setScreen(new GameScreen(game));
            }
            return;
        }

        updateHorizontalMovement(delta);
        if (Gdx.input.isKeyJustPressed(Input.Keys.UP) || Gdx.input.isKeyJustPressed(Input.Keys.X)) {
            session.tryRotateClockwise();
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.Z)) {
            session.tryRotateCounterClockwise();
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.C) || Gdx.input.isKeyJustPressed(Input.Keys.SHIFT_LEFT)
                || Gdx.input.isKeyJustPressed(Input.Keys.SHIFT_RIGHT)) {
            session.tryHold();
        }
        if (Gdx.input.isKeyPressed(Input.Keys.DOWN)) {
            gravityTimer += delta * 10f;
        }

        gravityTimer += delta;
        while (gravityTimer >= GRAVITY_SECONDS) {
            gravityTimer -= GRAVITY_SECONDS;
            session.tickGravity();
        }
    }

    private void updateHorizontalMovement(float delta) {
        float dt = Math.min(delta, 0.1f);
        boolean left = Gdx.input.isKeyPressed(Input.Keys.LEFT);
        boolean right = Gdx.input.isKeyPressed(Input.Keys.RIGHT);
        int direction = (left && !right) ? -1 : (right && !left) ? 1 : 0;

        if (direction == 0) {
            horizontalDirection = 0;
            horizontalTimer = 0f;
            horizontalRepeating = false;
            return;
        }
        if (direction != horizontalDirection) {
            horizontalDirection = direction;
            horizontalTimer = 0f;
            horizontalRepeating = false;
            session.tryMove(direction, 0);
            return;
        }
        horizontalTimer += dt;
        float rate = horizontalRepeating ? ARR_SECONDS : DAS_SECONDS;
        while (horizontalTimer >= rate) {
            horizontalTimer -= rate;
            if (!horizontalRepeating) {
                horizontalRepeating = true;
                rate = ARR_SECONDS;
            }
            session.tryMove(direction, 0);
        }
    }

    private void drawPanels() {
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(0.09f, 0.09f, 0.13f, 1f);
        shapes.rect(8, BOARD_Y, SIDE_LEFT - 16, BOARD_H);
        shapes.rect(BOARD_X + BOARD_W + 8, BOARD_Y, SIDE_RIGHT - 16, BOARD_H);
        shapes.end();

        shapes.begin(ShapeRenderer.ShapeType.Line);
        shapes.setColor(0.25f, 0.25f, 0.32f, 1f);
        shapes.rect(8, BOARD_Y, SIDE_LEFT - 16, BOARD_H);
        shapes.rect(BOARD_X + BOARD_W + 8, BOARD_Y, SIDE_RIGHT - 16, BOARD_H);
        shapes.rect(BOARD_X, BOARD_Y, BOARD_W, BOARD_H);
        shapes.end();
    }

    private void drawBoardBackground() {
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(0.1f, 0.1f, 0.14f, 1f);
        shapes.rect(BOARD_X, BOARD_Y, BOARD_W, BOARD_H);
        shapes.end();
    }

    private void drawPlacedBlocks() {
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        Board board = session.getBoard();
        for (int row = Board.HIDDEN_ROWS; row < Board.HEIGHT; row++) {
            for (int col = 0; col < Board.WIDTH; col++) {
                Cell cell = board.get(row, col);
                if (cell == null || cell.isEmpty()) {
                    continue;
                }
                drawCell(col, row, colorFor(cell));
            }
        }
        shapes.end();
    }

    private void drawCurrentPiece() {
        Tetromino current = session.getCurrent();
        if (current == null || session.isGameOver()) {
            return;
        }
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        int[][] mask = ShapeCatalog.mask(current.getType(), current.getRotation());
        Color color = colorFor(Cell.fromPiece(current.getType()));
        for (int mr = 0; mr < mask.length; mr++) {
            for (int mc = 0; mc < mask[mr].length; mc++) {
                if (mask[mr][mc] == 0) {
                    continue;
                }
                int row = current.getY() + mr;
                int col = current.getX() + mc;
                if (row < Board.HIDDEN_ROWS) {
                    continue;
                }
                drawCell(col, row, color);
            }
        }
        shapes.end();
    }

    private void drawCell(int col, int row, Color color) {
        float x = BOARD_X + col * CELL;
        float y = boardYForRow(row);
        shapes.setColor(color);
        shapes.rect(x + 1, y + 1, CELL - 2, CELL - 2);
    }

    private float boardYForRow(int row) {
        int visibleRow = row - Board.HIDDEN_ROWS;
        return BOARD_Y + (Board.VISIBLE_HEIGHT - 1 - visibleRow) * CELL;
    }

    private void drawGrid() {
        shapes.begin(ShapeRenderer.ShapeType.Line);
        shapes.setColor(0.20f, 0.20f, 0.26f, 1f);
        for (int c = 0; c <= Board.WIDTH; c++) {
            float x = BOARD_X + c * CELL;
            shapes.line(x, BOARD_Y, x, BOARD_Y + BOARD_H);
        }
        for (int r = 0; r <= Board.VISIBLE_HEIGHT; r++) {
            float y = BOARD_Y + r * CELL;
            shapes.line(BOARD_X, y, BOARD_X + BOARD_W, y);
        }
        shapes.end();
    }

    private void drawSidePieces() {
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        float leftCenter = 8 + (SIDE_LEFT - 16) / 2f;
        float rightCenter = BOARD_X + BOARD_W + 8 + (SIDE_RIGHT - 16) / 2f;
        float alpha = session.isHoldUsed() ? 0.35f : 1f;
        if (session.getHeld() != null) {
            drawMiniPiece(session.getHeld(), leftCenter, BOARD_Y + BOARD_H - 80, alpha);
        }
        int index = 0;
        for (PieceType type : session.getPreview()) {
            drawMiniPiece(type, rightCenter, BOARD_Y + BOARD_H - 80 - index * 95, 1f);
            index++;
        }
        shapes.end();
    }

    private void drawMiniPiece(PieceType type, float centerX, float centerY, float alpha) {
        int[][] mask = ShapeCatalog.mask(type, Rotation.R0);
        int minCol = 4;
        int maxCol = -1;
        int minRow = 4;
        int maxRow = -1;
        for (int r = 0; r < 4; r++) {
            for (int c = 0; c < 4; c++) {
                if (mask[r][c] != 0) {
                    minCol = Math.min(minCol, c);
                    maxCol = Math.max(maxCol, c);
                    minRow = Math.min(minRow, r);
                    maxRow = Math.max(maxRow, r);
                }
            }
        }
        if (maxCol < 0) return;
        float mini = 16f;
        float width = (maxCol - minCol + 1) * mini;
        float height = (maxRow - minRow + 1) * mini;
        float originX = centerX - width / 2f;
        float originY = centerY - height / 2f;
        Color color = colorFor(Cell.fromPiece(type));
        shapes.setColor(color.r, color.g, color.b, alpha);
        for (int r = minRow; r <= maxRow; r++) {
            for (int c = minCol; c <= maxCol; c++) {
                if (mask[r][c] != 0) {
                    shapes.rect(originX + (c - minCol) * mini + 1,
                            originY + (maxRow - r) * mini + 1, mini - 2, mini - 2);
                }
            }
        }
    }

    private void drawHud() {
        game.getBatch().setProjectionMatrix(camera.combined);
        game.getBatch().begin();
        game.getFont().setColor(Color.WHITE);

        game.getFont().getData().setScale(1.4f);
        game.getFont().draw(game.getBatch(), "TETRIS", BOARD_X + 95, WORLD_HEIGHT - 18);

        game.getFont().getData().setScale(0.9f);
        game.getFont().draw(game.getBatch(), "HOLD", 18, BOARD_Y + BOARD_H - 10);
        game.getFont().draw(game.getBatch(), "NEXT", BOARD_X + BOARD_W + 18, BOARD_Y + BOARD_H - 10);

        game.getFont().setColor(new Color(0.8f, 0.8f, 0.85f, 1f));
        game.getFont().draw(game.getBatch(), "PONTOS", 14, BOARD_Y + 230);
        game.getFont().draw(game.getBatch(), "0", 14, BOARD_Y + 210);
        game.getFont().draw(game.getBatch(), "NIVEL", 14, BOARD_Y + 160);
        game.getFont().draw(game.getBatch(), "1", 14, BOARD_Y + 140);
        game.getFont().draw(game.getBatch(), "LINHAS", 14, BOARD_Y + 90);
        game.getFont().draw(game.getBatch(), "0", 14, BOARD_Y + 70);

        game.getFont().setColor(new Color(0.65f, 0.65f, 0.72f, 1f));
        game.getFont().draw(game.getBatch(), "<- -> mover", 14, 68);
        game.getFont().draw(game.getBatch(), "Z/X/Up: girar", 14, 50);
        game.getFont().draw(game.getBatch(), "Baixo: cair", 14, 32);
        game.getFont().draw(game.getBatch(), "C: hold", 14, 14);

        if (session.isGameOver()) {
            game.getFont().setColor(Color.RED);
            game.getFont().getData().setScale(1.6f);
            game.getFont().draw(game.getBatch(), "GAME OVER", BOARD_X + 40, BOARD_Y + BOARD_H / 2f + 30);
            game.getFont().getData().setScale(1.0f);
            game.getFont().draw(game.getBatch(), "R / ENTER: reiniciar", BOARD_X + 55, BOARD_Y + BOARD_H / 2f - 10);
        }
        game.getBatch().end();
    }

    private Color colorFor(Cell cell) {
        return switch (cell) {
            case I -> new Color(0x00d8d8ff);
            case O -> new Color(0xf0f000ff);
            case T -> new Color(0xa000f0ff);
            case S -> new Color(0x00f000ff);
            case Z -> new Color(0xf00000ff);
            case J -> new Color(0x0000f0ff);
            case L -> new Color(0xf0a000ff);
            case EMPTY -> Color.DARK_GRAY;
        };
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void dispose() {
        shapes.dispose();
    }
}
