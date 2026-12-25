package com.example.tetris.rules;

public class Scoring {
    private int score;
    private int totalLines;
    private int level = 1;
    private int combo = -1;
    private boolean backToBack;

    public int getScore() {
        return score;
    }

    public int getTotalLines() {
        return totalLines;
    }

    public int getLevel() {
        return level;
    }

    public int getCombo() {
        return combo;
    }

    public boolean isBackToBack() {
        return backToBack;
    }

    public int addDropPoints(int cells, boolean hard) {
        int points = cells * (hard ? 2 : 1);
        score += points;
        return points;
    }

    public int registerLock(LockResult result) {
        int lines = result.clearedLines();
        int currentLevel = level;
        int points = 0;

        if (lines == 0) {
            combo = -1;
        } else {
            combo++;
            points = basePoints(lines, result.tSpin(), currentLevel);
            boolean difficult = result.tSpin() || lines == 4;
            if (difficult && backToBack) {
                points = (int) (points * 1.5f);
            }
            backToBack = difficult;
            if (combo > 0) {
                points += 50 * combo * currentLevel;
            }
            if (result.perfectClear()) {
                points += perfectClearPoints(lines, currentLevel);
            }
            totalLines += lines;
            level = 1 + totalLines / 10;
        }
        score += points;
        return points;
    }

    public static int basePoints(int lines, boolean tSpin, int level) {
        if (tSpin) {
            return switch (lines) {
                case 0 -> 400 * level;
                case 1 -> 800 * level;
                case 2 -> 1200 * level;
                case 3 -> 1600 * level;
                default -> 0;
            };
        }
        return switch (lines) {
            case 1 -> 100 * level;
            case 2 -> 300 * level;
            case 3 -> 500 * level;
            case 4 -> 800 * level;
            default -> 0;
        };
    }

    public static int perfectClearPoints(int lines, int level) {
        return switch (lines) {
            case 1 -> 800 * level;
            case 2 -> 1200 * level;
            case 3 -> 1800 * level;
            case 4 -> 2000 * level;
            default -> 0;
        };
    }

    public record LockResult(int clearedLines, boolean tSpin, boolean perfectClear, int points, int level) {
    }
}
