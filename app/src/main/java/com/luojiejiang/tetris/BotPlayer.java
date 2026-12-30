package com.luojiejiang.tetris;

/**
 * 对战电脑对手：用启发式评估每个落点，选择最优位置后硬降。
 */
public class BotPlayer {
    public final TetrisEngine engine;
    private long decisionTimer = 0;
    private int pendingAttack = 0;
    private int pieces = 0;
    private int lines = 0;
    private int attackCount = 0;

    public BotPlayer() {
        engine = new TetrisEngine();
        engine.listener = new TetrisEngine.Listener() {
            @Override
            public void onMove() {
            }

            @Override
            public void onRotate() {
            }

            @Override
            public void onLock() {
                pieces++;
            }

            @Override
            public void onLineClear(int count, int attack) {
                lines += count;
                pendingAttack += attack;
                attackCount += attack;
            }

            @Override
            public void onHardDrop() {
            }

            @Override
            public void onLevelUp(int newLevel) {
            }

            @Override
            public void onGameOver() {
            }
        };
    }

    public void start() {
        engine.start();
        decisionTimer = 0;
        pendingAttack = 0;
        pieces = 0;
        lines = 0;
        attackCount = 0;
    }

    public int takeAttack() {
        int a = pendingAttack;
        pendingAttack = 0;
        return a;
    }

    public int getPieces() {
        return pieces;
    }

    public int getLines() {
        return lines;
    }

    public int getAttackCount() {
        return attackCount;
    }

    public void addGarbage(int n) {
        engine.addPendingGarbage(n);
    }

    public void update(long dt) {
        if (engine.gameOver || !engine.running || engine.paused) return;
        engine.tick(dt);
        if (engine.gameOver) return;
        decisionTimer += dt;
        long interval = Math.max(300, 720 - engine.level * 20);
        if (decisionTimer >= interval && engine.currentType != 0) {
            decisionTimer = 0;
            decide();
        }
    }

    private void decide() {
        int type = engine.currentType;
        double bestScore = -1e18;
        int bestRot = -1;
        int bestX = 0;
        for (int rot = 0; rot < 4; rot++) {
            for (int x = -3; x <= TetrisEngine.COLS; x++) {
                if (!engine.validPlacement(rot, x, 0)) continue;
                int[] cells = TetrisEngine.CELLS[type][rot];
                int[][] b = engine.copyBoard();
                int y = 0;
                // 垂直下落
                while (true) {
                    boolean can = true;
                    for (int i = 0; i < 8; i += 2) {
                        int cx = x + cells[i];
                        int cy = y + 1 + cells[i + 1];
                        if (cy >= TetrisEngine.ROWS) {
                            can = false;
                            break;
                        }
                        if (cy >= 0 && b[cy][cx] != TetrisEngine.EMPTY) {
                            can = false;
                            break;
                        }
                    }
                    if (!can) break;
                    y++;
                }
                for (int i = 0; i < 8; i += 2) {
                    int cx = x + cells[i];
                    int cy = y + cells[i + 1];
                    if (cy >= 0 && cy < TetrisEngine.ROWS && cx >= 0 && cx < TetrisEngine.COLS) b[cy][cx] = type;
                }
                // 模拟消行
                int cleared = 0;
                int write = TetrisEngine.ROWS - 1;
                for (int r = TetrisEngine.ROWS - 1; r >= 0; r--) {
                    boolean full = true;
                    for (int col = 0; col < TetrisEngine.COLS; col++) {
                        if (b[r][col] == TetrisEngine.EMPTY) {
                            full = false;
                            break;
                        }
                    }
                    if (full) cleared++;
                    else {
                        if (write != r) System.arraycopy(b[r], 0, b[write], 0, TetrisEngine.COLS);
                        write--;
                    }
                }
                while (write >= 0) {
                    for (int col = 0; col < TetrisEngine.COLS; col++) b[write][col] = TetrisEngine.EMPTY;
                    write--;
                }
                double score = evaluate(b, cleared);
                if (score > bestScore) {
                    bestScore = score;
                    bestRot = rot;
                    bestX = x;
                }
            }
        }
        if (bestRot >= 0 && engine.forcePose(bestRot, bestX)) {
            engine.hardDrop();
        } else {
            engine.hardDrop();
        }
    }

    private static double evaluate(int[][] b, int cleared) {
        int aggregate = 0;
        int holes = 0;
        int bumpiness = 0;
        int maxHeight = 0;
        int[] heights = new int[TetrisEngine.COLS];
        for (int col = 0; col < TetrisEngine.COLS; col++) {
            int h = 0;
            boolean seenBlock = false;
            for (int r = 0; r < TetrisEngine.ROWS; r++) {
                if (b[r][col] != TetrisEngine.EMPTY) {
                    seenBlock = true;
                    h = TetrisEngine.ROWS - r;
                } else if (seenBlock) {
                    holes++;
                }
            }
            heights[col] = h;
            aggregate += h;
            maxHeight = Math.max(maxHeight, h);
        }
        for (int col = 0; col < TetrisEngine.COLS - 1; col++) bumpiness += Math.abs(heights[col] - heights[col + 1]);
        // 经典 Pierre Dellacherie 风格权重
        double score = -0.51 * aggregate + 0.76 * cleared - 0.36 * holes - 0.18 * bumpiness;
        if (maxHeight > 15) score -= (maxHeight - 15) * 2.0;
        return score;
    }
}
