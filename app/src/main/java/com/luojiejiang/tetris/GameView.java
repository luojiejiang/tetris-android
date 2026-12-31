package com.luojiejiang.tetris;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.MotionEvent;
import android.view.View;

import java.util.Locale;

/**
 * 游戏棋盘的自绘视图：棋盘、幽灵块、当前方块、Next 预览、对手信息与触屏手势。
 */
public class GameView extends View implements TetrisEngine.Listener {
    public interface GameEvents {
        void onLineClear(int lines, int attack);

        void onGameOver();

        void onLevelUp(int level);
    }

    public final TetrisEngine engine = new TetrisEngine();
    public GameEvents events;
    public boolean battle = false;
    public String opponentName = "电脑对手";
    public int opponentScore = 0;
    public int opponentLines = 0;
    public int opponentLevel = 1;
    public int incomingRows = 0;

    private PlayerData data;
    private Theme theme;
    private AudioFx audio;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private float density;
    private float cell = 20f;
    private float bx, by, panelX, panelW;
    private float padding;
    private int w, h;

    private float downX, downY, lastX, lastY;
    private long downTime;
    private boolean moved;
    private long lastTapTime = 0;

    public GameView(Context context) {
        super(context);
        init(context);
    }

    public GameView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    private void init(Context c) {
        data = new PlayerData(c);
        theme = Theme.of(data.theme);
        audio = AudioFx.get(c);
        density = getResources().getDisplayMetrics().density;
        engine.listener = this;
        setFocusable(true);
    }

    public void reloadSettings() {
        data.load();
        theme = Theme.of(data.theme);
        invalidate();
    }

    public void startGame() {
        engine.listener = this;
        engine.start();
        incomingRows = 0;
        invalidate();
    }

    public void setPaused(boolean paused) {
        engine.setPaused(paused);
        invalidate();
    }

    public void tick(long dt) {
        engine.tick(dt);
        invalidate();
    }

    public void moveLeft() {
        engine.move(-1);
    }

    public void moveRight() {
        engine.move(1);
    }

    public void rotateCw() {
        engine.rotate(1);
    }

    public void rotateCcw() {
        engine.rotate(-1);
    }

    public void rotate() {
        engine.rotate(data.rotateDir == 0 ? 1 : -1);
    }

    public void softDrop() {
        engine.softDrop();
    }

    public void hardDrop() {
        engine.hardDrop();
    }

    private float dp(float v) {
        return v * density;
    }

    private float sp(float v) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, v, getResources().getDisplayMetrics());
    }

    @Override
    protected void onSizeChanged(int width, int height, int oldw, int oldh) {
        super.onSizeChanged(width, height, oldw, oldh);
        w = width;
        h = height;
        padding = dp(8);
        panelW = Math.min(dp(96), w * 0.26f);
        float areaW = w - panelW - 3 * padding;
        float areaH = h - 2 * padding;
        cell = Math.min(areaW / 10f, areaH / 20f);
        if (cell < 1f) cell = 1f;
        float boardW = cell * 10f;
        float boardH = cell * 20f;
        bx = padding + Math.max(0, (areaW - boardW) / 2f);
        by = padding + Math.max(0, (areaH - boardH) / 2f);
        panelX = padding + areaW + padding;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (w == 0 || h == 0) return;
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(theme.bg);
        canvas.drawRect(0, 0, w, h, paint);

        float boardW = cell * 10f;
        float boardH = cell * 20f;
        paint.setColor(theme.board);
        canvas.drawRoundRect(new RectF(bx - dp(4), by - dp(4), bx + boardW + dp(4), by + boardH + dp(4)),
                dp(7), dp(7), paint);

        if (data.grid) {
            paint.setColor(theme.grid);
            paint.setStrokeWidth(Math.max(1f, dp(0.4f)));
            for (int i = 0; i <= 10; i++) {
                float x = bx + i * cell;
                canvas.drawLine(x, by, x, by + boardH, paint);
            }
            for (int j = 0; j <= 20; j++) {
                float y = by + j * cell;
                canvas.drawLine(bx, y, bx + boardW, y, paint);
            }
        }

        // 固定方块
        for (int r = 0; r < TetrisEngine.ROWS; r++) {
            for (int c = 0; c < TetrisEngine.COLS; c++) {
                int v = engine.board[r][c];
                if (v != 0) drawBlock(canvas, bx + c * cell, by + r * cell, cell, v, false);
            }
        }

        // 幽灵 + 当前方块
        if (engine.running && !engine.gameOver && engine.currentType != 0) {
            int ghostY = engine.currentY + engine.dropDistance();
            if (data.ghost && ghostY != engine.currentY) {
                drawPiece(canvas, engine.currentType, engine.currentRot, engine.currentX, ghostY, cell, true);
            }
            drawPiece(canvas, engine.currentType, engine.currentRot, engine.currentX, engine.currentY, cell, false);
        }

        // 干扰预警
        int pending = engine.pendingGarbage + incomingRows;
        if (pending > 0) {
            paint.setColor(theme.danger);
            float barW = Math.max(dp(3), dp(4));
            float top = by + boardH - Math.min(20, pending) * cell;
            RectF bar = new RectF(bx - dp(5), top, bx - dp(5) + barW, by + boardH);
            paint.setAlpha(230);
            canvas.drawRoundRect(bar, dp(2), dp(2), paint);
            paint.setAlpha(255);
            text(canvas, "⚠ 干扰 +" + pending, bx + dp(4), by + sp(12), 11, theme.danger, true, Paint.Align.LEFT);
        }

        drawPanel(canvas);

        if (engine.paused && engine.running) {
            paint.setColor(0x99000000);
            canvas.drawRect(0, 0, w, h, paint);
            text(canvas, "已暂停", w / 2f, h / 2f, 22, theme.text, true, Paint.Align.CENTER);
        } else if (!engine.running && !engine.gameOver) {
            paint.setColor(isDark(theme.bg) ? 0xAA101020 : 0xAAFFFFFF);
            canvas.drawRect(0, 0, w, h, paint);
            text(canvas, "准备开始", w / 2f, h / 2f - sp(8), 20, theme.text, true, Paint.Align.CENTER);
            text(canvas, "点击下方“开始 / 继续”", w / 2f, h / 2f + sp(18), 12, theme.subtext, false, Paint.Align.CENTER);
        }
    }

    private static boolean isDark(int color) {
        return (Color.red(color) * 299 + Color.green(color) * 587 + Color.blue(color) * 114) / 1000 < 128;
    }

    private void drawPiece(Canvas canvas, int type, int rot, int px, int py, float cellSize, boolean ghost) {
        int[] cells = TetrisEngine.CELLS[type][rot];
        for (int i = 0; i < 8; i += 2) {
            int cx = px + cells[i];
            int cy = py + cells[i + 1];
            if (cy >= 0 && cy < TetrisEngine.ROWS && cx >= 0 && cx < TetrisEngine.COLS) {
                drawBlock(canvas, bx + cx * cellSize, by + cy * cellSize, cellSize, type, ghost);
            }
        }
    }

    private void drawBlock(Canvas canvas, float x, float y, float size, int type, boolean ghost) {
        int color;
        if (type == TetrisEngine.GARBAGE) {
            color = 0xFF6E6E82;
        } else {
            color = Theme.pieceColor(data.skin, data.colorblind, type);
        }
        boolean pixel = "skin_pixel".equals(data.skin);
        float inset = pixel ? Math.max(1.5f, size * 0.10f) : Math.max(1f, size * 0.06f);
        float radius = pixel ? 1f : Math.max(2f, size * 0.14f);
        RectF rect = new RectF(x + inset, y + inset, x + size - inset, y + size - inset);
        paint.setStyle(Paint.Style.FILL);
        paint.setAlpha(255);
        if (ghost) {
            paint.setColor(color);
            paint.setAlpha(36);
            canvas.drawRoundRect(rect, radius, radius, paint);
            paint.setAlpha(150);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(Math.max(1.2f, size * 0.08f));
            canvas.drawRoundRect(rect, radius, radius, paint);
            paint.setStyle(Paint.Style.FILL);
            paint.setAlpha(255);
            return;
        }
        // 水晶皮肤半透明
        if ("skin_crystal".equals(data.skin)) paint.setAlpha(210);
        paint.setColor(color);
        canvas.drawRoundRect(rect, radius, radius, paint);
        paint.setAlpha(255);

        if (pixel) {
            // 像素皮肤：纯色块 + 深色描边 + 左上像素高光
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(Math.max(1f, size * 0.07f));
            paint.setColor(adjust(color, -0.55f));
            canvas.drawRoundRect(rect, radius, radius, paint);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(adjust(color, 0.5f));
            float px = rect.left + rect.width() * 0.16f;
            float py = rect.top + rect.height() * 0.16f;
            float ps = rect.width() * 0.16f;
            canvas.drawRect(px, py, px + ps, py + ps, paint);
        } else {
            // 霓虹皮肤：外发光描边
            if ("skin_neon".equals(data.skin)) {
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(Math.max(1.5f, size * 0.10f));
                paint.setColor(adjust(color, 0.55f));
                paint.setAlpha(110);
                float e = size * 0.06f;
                canvas.drawRoundRect(new RectF(rect.left - e, rect.top - e, rect.right + e, rect.bottom + e),
                        radius + e, radius + e, paint);
                paint.setStyle(Paint.Style.FILL);
                paint.setAlpha(255);
            }
            // 糖果 / 水晶皮肤：白色描边
            if ("skin_candy".equals(data.skin) || "skin_crystal".equals(data.skin)) {
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(Math.max(1f, size * 0.06f));
                paint.setColor(0xCCFFFFFF);
                canvas.drawRoundRect(rect, radius, radius, paint);
                paint.setStyle(Paint.Style.FILL);
            }
            // 黄金皮肤：斜向金属高光
            if ("skin_gold".equals(data.skin)) {
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(Math.max(1f, size * 0.08f));
                paint.setColor(0x66FFFFFF);
                canvas.drawLine(rect.left + rect.width() * 0.25f, rect.bottom - rect.height() * 0.25f,
                        rect.right - rect.width() * 0.25f, rect.top + rect.height() * 0.25f, paint);
                paint.setStyle(Paint.Style.FILL);
            }
            // 顶部高光
            paint.setColor(adjust(color, 0.35f));
            RectF hi = new RectF(rect.left + rect.width() * 0.08f, rect.top + rect.height() * 0.08f,
                    rect.right - rect.width() * 0.08f, rect.top + rect.height() * 0.36f);
            canvas.drawRoundRect(hi, radius * 0.7f, radius * 0.7f, paint);
            // 底部阴影
            paint.setColor(adjust(color, -0.32f));
            RectF lo = new RectF(rect.left + rect.width() * 0.08f, rect.bottom - rect.height() * 0.26f,
                    rect.right - rect.width() * 0.08f, rect.bottom - rect.height() * 0.06f);
            canvas.drawRoundRect(lo, radius * 0.7f, radius * 0.7f, paint);
        }

        // 色盲辅助图案
        if (data.colorblind && type != TetrisEngine.GARBAGE) {
            paint.setColor(0xCC000000);
            paint.setStrokeWidth(Math.max(1f, size * 0.07f));
            int mode = type % 4;
            if (mode == 0) {
                for (float f = 0.25f; f < 1f; f += 0.25f) {
                    canvas.drawLine(rect.left + rect.width() * f, rect.top, rect.left + rect.width() * f, rect.bottom, paint);
                }
            } else if (mode == 1) {
                for (float f = 0.25f; f < 1f; f += 0.25f) {
                    canvas.drawLine(rect.left, rect.top + rect.height() * f, rect.right, rect.top + rect.height() * f, paint);
                }
            } else if (mode == 2) {
                canvas.drawLine(rect.left, rect.top, rect.right, rect.bottom, paint);
            } else {
                canvas.drawCircle(rect.centerX(), rect.centerY(), Math.max(1f, size * 0.16f), paint);
            }
        }
    }

    private static int adjust(int color, float factor) {
        int r = Color.red(color), g = Color.green(color), b = Color.blue(color);
        if (factor >= 0) {
            r = (int) (r + (255 - r) * factor);
            g = (int) (g + (255 - g) * factor);
            b = (int) (b + (255 - b) * factor);
        } else {
            r = (int) (r * (1 + factor));
            g = (int) (g * (1 + factor));
            b = (int) (b * (1 + factor));
        }
        return Color.rgb(Math.max(0, Math.min(255, r)), Math.max(0, Math.min(255, g)), Math.max(0, Math.min(255, b)));
    }

    private void drawPanel(Canvas canvas) {
        float x = panelX;
        float y = dp(4);
        text(canvas, "NEXT", x + panelW / 2f, y + sp(11), 11, theme.subtext, true, Paint.Align.CENTER);
        float boxH = Math.min(panelW * 0.62f, h * 0.15f);
        float top = y + sp(16);
        for (int k = 0; k < 2; k++) {
            paint.setColor(theme.surface);
            canvas.drawRoundRect(new RectF(x, top, x + panelW, top + boxH), dp(6), dp(6), paint);
            int type = engine.nextQueue[k];
            if (type != 0) drawMiniPiece(canvas, type, x, top, panelW, boxH);
            top += boxH + dp(5);
        }
        float cy = top + sp(4);
        float lh = sp(17);
        text(canvas, "速度", x + dp(2), cy + sp(11), 10.5f, theme.subtext, false, Paint.Align.LEFT);
        text(canvas, String.format(Locale.US, "%.2fs", engine.speedSeconds()), x + panelW - dp(2), cy + sp(11), 12.5f, theme.text, true, Paint.Align.RIGHT);
        cy += lh;
        text(canvas, "行数", x + dp(2), cy + sp(11), 10.5f, theme.subtext, false, Paint.Align.LEFT);
        text(canvas, String.valueOf(engine.lines), x + panelW - dp(2), cy + sp(11), 12.5f, theme.text, true, Paint.Align.RIGHT);
        cy += lh;
        if (engine.comboCount > 0) {
            text(canvas, "连击 ×" + engine.comboCount, x + panelW / 2f, cy + sp(11), 11.5f, theme.combo, true, Paint.Align.CENTER);
            cy += lh;
        }
        if (battle) {
            cy += dp(4);
            text(canvas, "对手", x + dp(2), cy + sp(11), 10.5f, theme.subtext, false, Paint.Align.LEFT);
            cy += lh;
            String name = opponentName;
            if (name.length() > 7) name = name.substring(0, 7) + "…";
            text(canvas, name, x + panelW / 2f, cy + sp(11), 12, theme.accent2, true, Paint.Align.CENTER);
            cy += lh;
            text(canvas, "得分", x + dp(2), cy + sp(11), 10.5f, theme.subtext, false, Paint.Align.LEFT);
            text(canvas, String.valueOf(opponentScore), x + panelW - dp(2), cy + sp(11), 12, theme.text, true, Paint.Align.RIGHT);
            cy += lh;
            text(canvas, "行数", x + dp(2), cy + sp(11), 10.5f, theme.subtext, false, Paint.Align.LEFT);
            text(canvas, String.valueOf(opponentLines), x + panelW - dp(2), cy + sp(11), 12, theme.text, true, Paint.Align.RIGHT);
            cy += lh;
            if (cy < h - dp(4)) {
                int diff = engine.score - opponentScore;
                String st = diff > 0 ? "领先" : (diff < 0 ? "落后" : "持平");
                text(canvas, st, x + panelW / 2f, cy + sp(11), 11.5f, diff >= 0 ? theme.accent : theme.danger, true, Paint.Align.CENTER);
            }
        }
    }

    private void drawMiniPiece(Canvas canvas, int type, float x, float top, float boxW, float boxH) {
        int[] cells = TetrisEngine.CELLS[type][0];
        int minX = 9, maxX = -9, minY = 9, maxY = -9;
        for (int i = 0; i < 8; i += 2) {
            minX = Math.min(minX, cells[i]);
            maxX = Math.max(maxX, cells[i]);
            minY = Math.min(minY, cells[i + 1]);
            maxY = Math.max(maxY, cells[i + 1]);
        }
        int cols = maxX - minX + 1;
        int rows = maxY - minY + 1;
        float s = Math.min((boxW - dp(12)) / cols, (boxH - dp(10)) / rows);
        float ox = x + (boxW - cols * s) / 2f - minX * s;
        float oy = top + (boxH - rows * s) / 2f - minY * s;
        for (int i = 0; i < 8; i += 2) {
            drawBlock(canvas, ox + cells[i] * s, oy + cells[i + 1] * s, s, type, false);
        }
    }

    private void text(Canvas canvas, String s, float x, float y, float sizeSp, int color, boolean bold, Paint.Align align) {
        paint.setStyle(Paint.Style.FILL);
        paint.setTypeface(bold ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
        paint.setTextSize(sp(sizeSp));
        paint.setColor(color);
        paint.setTextAlign(align);
        paint.setAlpha(255);
        canvas.drawText(s, x, y, paint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        if (w == 0) return super.onTouchEvent(e);
        if (!engine.running || engine.paused || engine.gameOver) {
            return true;
        }
        float x = e.getX();
        float y = e.getY();
        float boardW = cell * 10f;
        float boardH = cell * 20f;
        boolean inBoard = x >= bx && x <= bx + boardW && y >= by && y <= by + boardH;
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                downX = lastX = x;
                downY = lastY = y;
                downTime = System.currentTimeMillis();
                moved = false;
                return true;
            case MotionEvent.ACTION_MOVE:
                if (!inBoard) return true;
                float dx = x - lastX;
                float dy = y - lastY;
                float threshold = cell * 0.75f;
                if (Math.abs(dx) >= threshold && Math.abs(dx) > Math.abs(dy)) {
                    int steps = (int) (dx / threshold);
                    for (int i = 0; i < Math.abs(steps); i++) engine.move(steps > 0 ? 1 : -1);
                    lastX = x;
                    moved = true;
                } else if (dy >= threshold) {
                    int steps = (int) (dy / threshold);
                    for (int i = 0; i < steps; i++) engine.softDrop();
                    lastY = y;
                    moved = true;
                }
                return true;
            case MotionEvent.ACTION_UP:
                long dt = System.currentTimeMillis() - downTime;
                float totalDy = y - downY;
                if (!moved && dt < 300) {
                    long now = System.currentTimeMillis();
                    if (data.doubleTap && now - lastTapTime < 280) {
                        engine.hardDrop();
                        lastTapTime = 0;
                    } else {
                        engine.rotate(data.rotateDir == 0 ? 1 : -1);
                        lastTapTime = now;
                    }
                } else if (totalDy > cell * 6f && dt < 380) {
                    engine.hardDrop();
                }
                return true;
            case MotionEvent.ACTION_CANCEL:
                return true;
            default:
                break;
        }
        return super.onTouchEvent(e);
    }

    /* -------------------- TetrisEngine.Listener -------------------- */

    @Override
    public void onMove() {
        audio.sfx(AudioFx.SFX_MOVE);
        invalidate();
    }

    @Override
    public void onRotate() {
        audio.sfx(AudioFx.SFX_ROTATE);
        invalidate();
    }

    @Override
    public void onLock() {
        audio.sfx(AudioFx.SFX_LOCK);
        audio.vibrate(10);
        invalidate();
    }

    @Override
    public void onLineClear(int lines, int attack) {
        audio.lineClear(lines);
        audio.vibrate(28);
        if (events != null) events.onLineClear(lines, attack);
        invalidate();
    }

    @Override
    public void onHardDrop() {
        invalidate();
    }

    @Override
    public void onLevelUp(int newLevel) {
        if (events != null) events.onLevelUp(newLevel);
    }

    @Override
    public void onGameOver() {
        if (events != null) events.onGameOver();
        invalidate();
    }
}
