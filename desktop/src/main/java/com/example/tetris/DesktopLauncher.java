package com.example.tetris;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;

public class DesktopLauncher {
    public static void main(String[] args) {
        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setTitle("Tetris");
        config.setWindowedMode(600, 800);
        config.useVsync(true);
        config.setForegroundFPS(60);
        new Lwjgl3Application(new TetrisGame(), config);
    }
}
