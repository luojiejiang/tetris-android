package com.luojiejiang.tetris;

import java.util.Random;

/**
 * 纯 Java 俄罗斯方块核心逻辑（10x20，7-bag，SRS 踢墙，消行计分，连击，垃圾行）。
 */
public class TetrisEngine {
    public static final int COLS = 10;
    public static final int ROWS = 20;
    public static final int EMPTY = 0;
    public static final int GARBAGE = 8;

    public static final int PIECE_I = 1, PIECE_O = 2, PIECE_T = 3, PIECE_S = 4, PIECE_Z = 5, PIECE_J = 6, PIECE_L = 7;

    public interface Listener {
        void onMove();

        void onRotate();

        void onLock();

        void onLineClear(int lines, int attack);

        void onHardDrop();

        void onLevelUp(int newLevel);

        void onGameOver();
    }

    /** 方块形状：[类型][旋转][x0,y0,x1,y1,x2,y2,x3,y3] */
    public static final int[][][] CELLS = new int[8][4][];
    private static final int[][][] KICK_JLSTZ_CW;
    private static final int[][][] KICK_JLSTZ_CCW;
    private static final int[][][] KICK_I_CW;
    private static final int[][][] KICK_I_CCW;

    private static int[] c(int... v) {
        return v;
    }

    static {
        CELLS[PIECE_I] = new int[][]{
                c(0, 0, 1, 0, 2, 0, 3, 0),
                c(2, 0, 2, 1, 2, 2, 2, 3),
                c(0, 1, 1, 1, 2, 1, 3, 1),
                c(1, 0, 1, 1, 1, 2, 1, 3)
        };
        CELLS[PIECE_O] = new int[][]{
                c(0, 0, 1, 0, 0, 1, 1, 1),
                c(0, 0, 1, 0, 0, 1, 1, 1),
                c(0, 0, 1, 0, 0, 1, 1, 1),
                c(0, 0, 1, 0, 0, 1, 1, 1)
        };
        CELLS[PIECE_T] = new int[][]{
                c(1, 0, 0, 1, 1, 1, 2, 1),
                c(1, 0, 1, 1, 2, 1, 1, 2),
                c(0, 1, 1, 1, 2, 1, 1, 2),
                c(1, 0, 0, 1, 1, 1, 1, 2)
        };
        CELLS[PIECE_S] = new int[][]{
                c(1, 0, 2, 0, 0, 1, 1, 1),
                c(1, 0, 1, 1, 2, 1, 2, 2),
                c(1, 1, 2, 1, 0, 2, 1, 2),
                c(0, 0, 0, 1, 1, 1, 1, 2)
        };
        CELLS[PIECE_Z] = new int[][]{
                c(0, 0, 1, 0, 1, 1, 2, 1),
                c(2, 0, 1, 1, 2, 1, 1, 2),
                c(0, 1, 1, 1, 1, 2, 2, 2),
                c(1, 0, 0, 1, 1, 1, 0, 2)
        };
        CELLS[PIECE_J] = new int[][]{
                c(0, 0, 0, 1, 1, 1, 2, 1),
                c(1, 0, 2, 0, 1, 1, 1, 2),
                c(0, 1, 1, 1, 2, 1, 2, 2),
                c(1, 0, 1, 1, 0, 2, 1, 2)
        };
        CELLS[PIECE_L] = new int[][]{
                c(2, 0, 0, 1, 1, 1, 2, 1),
                c(1, 0, 1, 1, 1, 2, 2, 2),
                c(0, 1, 1, 1, 2, 1, 0, 2),
                c(0, 0, 1, 0, 1, 1, 1, 2)
        };

        KICK_JLSTZ_CW = new int[][][]{
                {{0, 0}, {-1, 0}, {-1, -1}, {0, 2}, {-1, 2}},
                {{0, 0}, {1, 0}, {1, 1}, {0, -2}, {1, -2}},
                {{0, 0}, {1, 0}, {1, -1}, {0, 2}, {1, 2}},
                {{0, 0}, {-1, 0}, {-1, 1}, {0, -2}, {-1, -2}}
        };
        KICK_JLSTZ_CCW = new int[][][]{
                {{0, 0}, {1, 0}, {1, -1}, {0, 2}, {1, 2}},
                {{0, 0}, {1, 0}, {1, 1}, {0, -2}, {1, -2}},
                {{0, 0}, {-1, 0}, {-1, -1}, {0, 2}, {-1, 2}},
                {{0, 0}, {-1, 0}, {-1, 1}, {0, -2}, {-1, -2}}
        };
        KICK_I_CW = new int[][][]{
                {{0, 0}, {-2, 0}, {1, 0}, {-2, 1}, {1, -2}},
                {{0, 0}, {-1, 0}, {2, 0}, {-1, -2}, {2, 1}},
                {{0, 0}, {2, 0}, {-1, 0}, {2, -1}, {-1, 2}},
                {{0, 0}, {1, 0}, {-2, 0}, {1, 2}, {-2, -1}}
        };
        KICK_I_CCW = new int[][][]{
                {{0, 0}, {-1, 0}, {2, 0}, {-1, -2}, {2, 1}},
                {{0, 0}, {2, 0}, {-1, 0}, {2, -1}, {-1, 2}},
                {{0, 0}, {1, 0}, {-2, 0}, {1, 2}, {-2, -1}},
                {{0, 0}, {-2, 0}, {1, 0}, {-2, 1}, {1, -2}}
        };
    }

    public int[][] board = new int[ROWS][COLS];
    public int currentType = 0;
    public int currentRot = 0;
    public int currentX = 0;
    public int currentY = 0;
    public int[] nextQueue = new int[5];
    public int score = 0;
    public int lines = 0;
    public int level = 1;
    public int comboCount = 0; // 连续消行次数
    public int pendingGarbage = 0;
    public boolean gameOver = false;
    public boolean running = false;
    public boolean paused = false;
    /** 经典模式难度：下落间隔 = 基准 / speedMultiplier */
    public float speedMultiplier = 1f;
    public float scoreMultiplier = 1f;
    public float attackMultiplier = 1f;
    public int shieldCount = 0;
    public boolean frozen = false;
    public int usedPiecesMask = 0;
    public int misplaceCount = 0;
    public boolean lastLockMisplaced = false;
    public int hardDrops = 0;
    public Listener listener;

    private final Random random = new Random();
    private final int[] bag = new int[7];
    private int bagPos = 7;
    private long fallAcc = 0;
    private long lockTimer = 0;

    public TetrisEngine() {
        reset();
    }

    public TetrisEngine(Listener l) {
        this.listener = l;
        reset();
    }

    public void reset() {
        for (int r = 0; r < ROWS; r++) for (int c = 0; c < COLS; c++) board[r][c] = EMPTY;
        score = 0;
        lines = 0;
        level = 1;
        comboCount = 0;
        pendingGarbage = 0;
        gameOver = false;
        running = false;
        paused = false;
        fallAcc = 0;
        lockTimer = 0;
        bagPos = 7;
        misplaceCount = 0;
        lastLockMisplaced = false;
        hardDrops = 0;
        scoreMultiplier = 1f;
        attackMultiplier = 1f;
        shieldCount = 0;
        frozen = false;
        usedPiecesMask = 0;
        for (int i = 0; i < nextQueue.length; i++) nextQueue[i] = drawBag();
        currentType = 0;
    }

    private int drawBag() {
        if (bagPos >= 7) {
            for (int i = 0; i < 7; i++) bag[i] = i + 1;
            for (int i = 6; i > 0; i--) {
                int j = random.nextInt(i + 1);
                int t = bag[i];
                bag[i] = bag[j];
                bag[j] = t;
            }
            bagPos = 0;
        }
        return bag[bagPos++];
    }

    public void start() {
        reset();
        running = true;
        paused = false;
        spawn();
    }

    public void setPaused(boolean p) {
        paused = p;
    }

    /** 非对局时的预览（让面板显示下一块） */
    public void preparePreview() {
        if (currentType == 0) {
            for (int i = 0; i < nextQueue.length; i++) nextQueue[i] = drawBag();
        }
    }

    private static int widthOf(int type) {
        return type == PIECE_I ? 4 : (type == PIECE_O ? 2 : 3);
    }

    private void spawn() {
        currentType = nextQueue[0];
        for (int i = 0; i < nextQueue.length - 1; i++) nextQueue[i] = nextQueue[i + 1];
        nextQueue[nextQueue.length - 1] = drawBag();
        currentRot = 0;
        currentX = (COLS - widthOf(currentType)) / 2;
        currentY = 0;
        fallAcc = 0;
        lockTimer = 0;
        if (!valid(currentType, currentRot, currentX, currentY)) {
            gameOver = true;
            running = false;
            if (listener != null) listener.onGameOver();
        }
    }

    private boolean valid(int type, int rot, int x, int y) {
        if (type <= 0) return false;
        int[] cells = CELLS[type][rot];
        for (int i = 0; i < 8; i += 2) {
            int cx = x + cells[i];
            int cy = y + cells[i + 1];
            if (cx < 0 || cx >= COLS || cy >= ROWS) return false;
            if (cy >= 0 && board[cy][cx] != EMPTY) return false;
        }
        return true;
    }

    private boolean canMoveDown() {
        return valid(currentType, currentRot, currentX, currentY + 1);
    }

    public boolean validPlacement(int rot, int x, int y) {
        return valid(currentType, rot, x, y);
    }

    public boolean move(int dx) {
        if (!running || paused || gameOver) return false;
        if (valid(currentType, currentRot, currentX + dx, currentY)) {
            currentX += dx;
            lockTimer = 0;
            if (listener != null) listener.onMove();
            return true;
        }
        return false;
    }

    public boolean rotate(int dir) {
        if (!running || paused || gameOver) return false;
        if (currentType == PIECE_O) return false;
        int from = currentRot;
        int to = (from + (dir > 0 ? 1 : 3)) % 4;
        int[][] kicks;
        if (currentType == PIECE_I) {
            kicks = (dir > 0 ? KICK_I_CW : KICK_I_CCW)[from];
        } else {
            kicks = (dir > 0 ? KICK_JLSTZ_CW : KICK_JLSTZ_CCW)[from];
        }
        for (int[] k : kicks) {
            if (valid(currentType, to, currentX + k[0], currentY + k[1])) {
                currentX += k[0];
                currentY += k[1];
                currentRot = to;
                lockTimer = 0;
                if (listener != null) listener.onRotate();
                return true;
            }
        }
        return false;
    }

    public void softDrop() {
        if (!running || paused || gameOver) return;
        if (canMoveDown()) {
            currentY++;
            lockTimer = 0;
        }
    }

    public int dropDistance() {
        int d = 0;
        while (valid(currentType, currentRot, currentX, currentY + d + 1)) d++;
        return d;
    }

    public void hardDrop() {
        if (!running || paused || gameOver) return;
        int d = dropDistance();
        currentY += d;
        hardDrops++;
        if (listener != null) listener.onHardDrop();
        lockPiece();
    }

    public void tick(long dt) {
        if (!running || paused || gameOver || frozen) return;
        long d = Math.max(0, Math.min(dt, 250));
        if (!canMoveDown()) {
            lockTimer += d;
            if (lockTimer >= 250) lockPiece();
            return;
        }
        lockTimer = 0;
        fallAcc += d;
        long interval = gravityInterval();
        int guard = 0;
        while (fallAcc >= interval && guard++ < 40) {
            fallAcc -= interval;
            if (canMoveDown()) currentY++;
            else break;
        }
    }

    /** 当前等级的下落间隔（毫秒） */
    public long gravityInterval() {
        long base;
        if (level <= 10) base = Math.round(800.0 - (level - 1) * (500.0 / 9.0));
        else if (level <= 20) base = Math.round(300.0 - (level - 11) * (200.0 / 9.0));
        else if (level <= 30) base = Math.round(100.0 - (level - 21) * (50.0 / 9.0));
        else base = 50;
        return Math.max(20, Math.round(base / Math.max(0.2f, speedMultiplier)));
    }

    /** 顶出所需毫秒，用于界面展示“速度” */
    public double speedSeconds() {
        return gravityInterval() / 1000.0;
    }

    public void lockPiece() {
        if (currentType == 0 || gameOver) return;
        usedPiecesMask |= 1 << (currentType - 1);
        int[] cells = CELLS[currentType][currentRot];
        boolean topOut = false;
        int holesBefore = countHoles(board);
        for (int i = 0; i < 8; i += 2) {
            int cx = currentX + cells[i];
            int cy = currentY + cells[i + 1];
            if (cy < 0) {
                topOut = true;
            } else if (cy < ROWS && cx >= 0 && cx < COLS) {
                board[cy][cx] = currentType;
            }
        }
        int cleared = clearLines();
        int holesAfter = countHoles(board);
        lastLockMisplaced = holesAfter > holesBefore;
        if (lastLockMisplaced) misplaceCount++;
        int attack = 0;
        if (cleared > 0) {
            comboCount++;
            long base;
            switch (cleared) {
                case 1:
                    base = 100;
                    break;
                case 2:
                    base = 300;
                    break;
                case 3:
                    base = 500;
                    break;
                default:
                    base = 800;
                    break;
            }
            long gain = base * level + 50L * comboCount * level;
            addScore(gain);
            int comboExtra = Math.max(0, comboCount - 1);
            if (cleared == 2) attack = 1 + comboExtra;
            else if (cleared == 3) attack = Math.min(4, 2 + comboExtra);
            else if (cleared >= 4) attack = Math.min(6, 4 + comboExtra);
            attack = Math.round(attack * Math.max(0f, attackMultiplier));
            attack = Math.max(0, Math.min(6, attack));
            if (listener != null) listener.onLineClear(cleared, attack);
        } else {
            comboCount = 0;
        }
        if (cleared > 0) {
            int oldLevel = level;
            lines += cleared;
            level = 1 + lines / 10;
            if (level != oldLevel && listener != null) listener.onLevelUp(level);
            // 消行抵消待降下的干扰
            if (pendingGarbage > 0) {
                int cancel = Math.min(pendingGarbage, cleared);
                pendingGarbage -= cancel;
            }
        }
        if (pendingGarbage > 0) {
            applyGarbage(pendingGarbage);
            pendingGarbage = 0;
        }
        if (listener != null) listener.onLock();
        if (topOut) {
            gameOver = true;
            running = false;
            if (listener != null) listener.onGameOver();
            return;
        }
        spawn();
    }

    private int clearLines() {
        int cleared = 0;
        int write = ROWS - 1;
        for (int r = ROWS - 1; r >= 0; r--) {
            boolean full = true;
            for (int col = 0; col < COLS; col++) {
                if (board[r][col] == EMPTY) {
                    full = false;
                    break;
                }
            }
            if (full) {
                cleared++;
            } else {
                if (write != r) System.arraycopy(board[r], 0, board[write], 0, COLS);
                write--;
            }
        }
        while (write >= 0) {
            for (int col = 0; col < COLS; col++) board[write][col] = EMPTY;
            write--;
        }
        return cleared;
    }

    private static int countHoles(int[][] b) {
        int holes = 0;
        for (int col = 0; col < COLS; col++) {
            boolean seen = false;
            for (int r = 0; r < ROWS; r++) {
                if (b[r][col] != EMPTY) seen = true;
                else if (seen) holes++;
            }
        }
        return holes;
    }

    public void addPendingGarbage(int n) {
        if (n <= 0 || gameOver) return;
        if (shieldCount > 0) {
            shieldCount--;
            return;
        }
        pendingGarbage = Math.min(6, pendingGarbage + n);
    }

    private void addScore(long gain) {
        if (gain <= 0) return;
        long scaled = Math.round(gain * Math.max(0f, scoreMultiplier));
        score = (int) Math.min(Integer.MAX_VALUE, score + scaled);
    }

    /** 清行炸弹：清除底部3行（上方方块下落），按3消计分并计入消行，空行不计分。 */
    public void bombClear() {
        if (gameOver || !running) return;
        boolean hasBlocks = false;
        for (int r = ROWS - 3; r < ROWS && !hasBlocks; r++) {
            for (int c = 0; c < COLS; c++) {
                if (board[r][c] != EMPTY) {
                    hasBlocks = true;
                    break;
                }
            }
        }
        for (int r = ROWS - 1; r >= 3; r--) System.arraycopy(board[r - 3], 0, board[r], 0, COLS);
        for (int r = 0; r < 3; r++) for (int c = 0; c < COLS; c++) board[r][c] = EMPTY;
        comboCount = 0;
        if (pendingGarbage > 0) pendingGarbage = Math.max(0, pendingGarbage - 3);
        if (!hasBlocks) return;
        addScore(500L * level);
        int oldLevel = level;
        lines += 3;
        level = 1 + lines / 10;
        if (level != oldLevel && listener != null) listener.onLevelUp(level);
        if (listener != null) listener.onLineClear(3, 0);
    }

    public void applyGarbage(int n) {
        if (n <= 0) return;
        for (int k = 0; k < n; k++) {
            for (int r = 0; r < ROWS - 1; r++) System.arraycopy(board[r + 1], 0, board[r], 0, COLS);
            int gap = random.nextInt(COLS);
            for (int col = 0; col < COLS; col++) {
                board[ROWS - 1][col] = (col == gap) ? EMPTY : GARBAGE;
            }
        }
    }

    /** 供 AI 直接设定旋转与横向位置 */
    public boolean forcePose(int rot, int x) {
        if (currentType == 0 || gameOver) return false;
        if (valid(currentType, rot, x, currentY)) {
            currentRot = rot % 4;
            currentX = x;
            lockTimer = 0;
            return true;
        }
        return false;
    }

    public int[][] copyBoard() {
        int[][] b = new int[ROWS][COLS];
        for (int r = 0; r < ROWS; r++) System.arraycopy(board[r], 0, b[r], 0, COLS);
        return b;
    }
}
