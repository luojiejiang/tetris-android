package com.luojiejiang.tetris;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Arrays;
import java.util.Calendar;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/** 游戏界面：经典模式与对战模式，含游戏循环、道具栏与结算。 */
public class GameActivity extends BaseActivity implements GameView.GameEvents {
    public static final String EXTRA_MODE = "mode";
    public static final String EXTRA_OPPONENT = "opponent";

    private static final int BATTLE_LIMIT_MS = 180000;
    private static final int LOCK_DAS = 170;
    private static final int LOCK_ARR = 50;

    private static final String[] ITEM_ORDER = {"slow", "bomb", "freeze", "double", "shield", "attack2", "time"};
    private static final int[] ITEM_CAPS = {2, 1, 2, 1, 1, 1, 1};
    private static final String[] ITEM_SHORT = {"🐢减速", "💣炸弹", "❄️冻结", "💎双倍", "🛡️护盾", "⚡干扰×2", "⏱️+30s"};

    private GameView gameView;
    private boolean battle;
    private String opponentName = "电脑对手";
    private BotPlayer bot;
    private final Handler handler = new Handler(Looper.getMainLooper());

    private boolean over = false;
    private boolean paused = false;
    private boolean loopRunning = false;
    private boolean wasBackground = false;
    private boolean resultShown = false;
    private boolean pauseShowing = false;
    private AlertDialog pauseDialog;
    private AlertDialog matchingDialog;
    private AlertDialog resultDialog;

    private long lastTick = 0;
    private long startRealtime = 0;
    private long battleEndAt = 0;
    private long lastClearRealtime = -1;
    private long lastTitleUpdate = 0;
    private long slowUntil = 0;
    private long freezeUntil = 0;
    private long doubleUntil = 0;
    private long attack2Until = 0;
    private long freezeCooldownUntil = 0;

    private int timeBonusMs = 0;
    private final int[] itemUseCounts = new int[7];
    private final Map<String, Button> itemButtons = new LinkedHashMap<String, Button>();

    private boolean bombing = false;
    private int gameTetris = 0;
    private int tetrisTypeMask = 0;
    private int linesAtMaxSpeedInGame = 0;
    private long firstClearAt = -1;
    private int maxComboInGame = 0;
    private boolean garbageDanger = false;
    private boolean deficit2000 = false;
    private boolean symmetryInGame = false;
    private boolean midnightInGame = false;
    private boolean stageMatchPending = false;

    private TextView titleText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        battle = "battle".equals(getIntent().getStringExtra(EXTRA_MODE));
        String custom = getIntent().getStringExtra(EXTRA_OPPONENT);
        if (custom != null && !custom.trim().isEmpty()) opponentName = custom.trim();
        buildUi();

        gameView.events = this;
        gameView.reloadSettings();
        gameView.battle = battle;
        gameView.opponentName = opponentName;
        if (battle) {
            startMatching();
        } else {
            startRun();
        }
    }

    private void buildUi() {
        LinearLayout root = Ui.column(this);
        root.setBackgroundColor(theme.bg);

        LinearLayout top = Ui.row(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.setPadding(pad(6), pad(6), pad(8), pad(2));
        TextView back = Ui.text(this, "‹", theme.text, 28, true);
        back.setPadding(pad(10), 0, pad(10), pad(4));
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showPauseDialog();
            }
        });
        top.addView(back);
        titleText = Ui.text(this, battle ? "对战模式" : "经典模式", theme.text, 16, true);
        top.addView(titleText, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        Button pause = Ui.button(this, "⏸ 暂停", theme.grid, theme.text, 12, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showPauseDialog();
            }
        });
        top.addView(pause, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, pad(38)));
        root.addView(top, matchWrap());

        gameView = new GameView(this);
        root.addView(gameView, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        HorizontalScrollView hsv = new HorizontalScrollView(this);
        hsv.setHorizontalScrollBarEnabled(false);
        LinearLayout itemBar = Ui.row(this);
        itemBar.setPadding(pad(6), pad(2), pad(6), pad(2));
        for (int i = 0; i < ITEM_ORDER.length; i++) {
            final String id = ITEM_ORDER[i];
            Button b = Ui.button(this, ITEM_SHORT[i], theme.grid, theme.text, 11.5f, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    useItem(id);
                }
            });
            b.setPadding(pad(8), pad(4), pad(8), pad(4));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, pad(38));
            lp.setMargins(pad(3), 0, pad(3), 0);
            itemBar.addView(b, lp);
            itemButtons.put(id, b);
        }
        hsv.addView(itemBar, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(hsv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, pad(44)));

        LinearLayout controls = Ui.row(this);
        controls.setGravity(Gravity.CENTER);
        controls.setPadding(pad(5), pad(3), pad(5), pad(10));
        int h = data.buttonSize == 0 ? 52 : (data.buttonSize == 2 ? 74 : 62);
        int ch = pad(h);

        Button left = Ui.button(this, "◀", theme.button, 0xFFFFFFFF, 22, null);
        Ui.autoRepeat(left, new Runnable() {
            @Override
            public void run() {
                gameView.moveLeft();
            }
        }, LOCK_DAS, LOCK_ARR);
        Button down = Ui.button(this, "⬇", theme.button, 0xFFFFFFFF, 22, null);
        Ui.autoRepeat(down, new Runnable() {
            @Override
            public void run() {
                gameView.softDrop();
            }
        }, 90, 32);
        Button right = Ui.button(this, "▶", theme.button, 0xFFFFFFFF, 22, null);
        Ui.autoRepeat(right, new Runnable() {
            @Override
            public void run() {
                gameView.moveRight();
            }
        }, LOCK_DAS, LOCK_ARR);
        Button rotate = Ui.button(this, "↻", theme.accent, 0xFFFFFFFF, 24, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AudioFx.get(GameActivity.this).sfx(AudioFx.SFX_ROTATE);
                gameView.rotate();
            }
        });
        Button drop = Ui.button(this, "⤓", theme.accent2, 0xFFFFFFFF, 24, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                gameView.hardDrop();
            }
        });

        controls.addView(left, weightButton(ch, 1f));
        controls.addView(down, weightButton(ch, 1f));
        controls.addView(right, weightButton(ch, 1f));
        controls.addView(rotate, weightButton(ch, 1.25f));
        controls.addView(drop, weightButton(ch, 1.1f));
        root.addView(controls, matchWrap());

        setContentView(root);
    }

    private LinearLayout.LayoutParams weightButton(int height, float weight) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, height, weight);
        p.setMargins(pad(3), 0, pad(3), 0);
        return p;
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (isFinishing()) return;
        if (!data.theme.equals(boundTheme)) return;
        if (gameView == null) return;
        gameView.reloadSettings();
        refreshItemBar();
        if (wasBackground && !over && !resultShown && !pauseShowing) {
            wasBackground = false;
            showPauseDialog();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        wasBackground = true;
        if (gameView != null) {
            paused = true;
            gameView.setPaused(true);
        }
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        dismissQuietly(pauseDialog);
        dismissQuietly(matchingDialog);
        dismissQuietly(resultDialog);
        super.onDestroy();
    }

    private void dismissQuietly(AlertDialog d) {
        try {
            if (d != null && d.isShowing()) d.dismiss();
        } catch (Throwable ignored) {
        }
    }

    @Override
    public void onBackPressed() {
        if (over) {
            super.onBackPressed();
        } else {
            showPauseDialog();
        }
    }

    private void startMatching() {
        paused = true;
        stageMatchPending = true;
        matchingDialog = new AlertDialog.Builder(this, android.R.style.Theme_Material_Light_Dialog_Alert)
                .setTitle("匹配中…")
                .setMessage("正在寻找水平相近的对手（等级差 ≤ 3）\n" + opponentName + " 正在赶来")
                .setCancelable(false)
                .show();
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                dismissQuietly(matchingDialog);
                matchingDialog = null;
                stageMatchPending = false;
                if (over || isFinishing()) return;
                startRun();
            }
        }, 900);
    }

    private void startRun() {
        stageMatchPending = false;
        over = false;
        resultShown = false;
        paused = false;
        paused = false;
        wasBackground = false;
        pauseShowing = false;
        lastClearRealtime = -1;
        slowUntil = freezeUntil = doubleUntil = attack2Until = 0;
        freezeCooldownUntil = 0;
        timeBonusMs = 0;
        Arrays.fill(itemUseCounts, 0);
        gameTetris = 0;
        tetrisTypeMask = 0;
        linesAtMaxSpeedInGame = 0;
        firstClearAt = -1;
        maxComboInGame = 0;
        garbageDanger = false;
        deficit2000 = false;
        symmetryInGame = false;
        bombing = false;

        gameView.battle = battle;
        gameView.opponentName = opponentName;
        gameView.opponentScore = 0;
        gameView.opponentLines = 0;
        gameView.opponentLevel = 1;
        gameView.incomingRows = 0;
        gameView.startGame();
        TetrisEngine e = gameView.engine;
        e.speedMultiplier = 1f;
        e.scoreMultiplier = 1f;
        e.attackMultiplier = 1f;
        e.shieldCount = 0;
        e.frozen = false;

        if (battle) {
            bot = new BotPlayer();
            bot.start();
            gameView.opponentName = opponentName;
        } else {
            bot = null;
        }

        Calendar cal = Calendar.getInstance();
        int hour = cal.get(Calendar.HOUR_OF_DAY);
        midnightInGame = hour >= 0 && hour < 4;

        int themeIdx = 0;
        for (int i = 0; i < PlayerData.THEME_IDS.length; i++) {
            if (PlayerData.THEME_IDS[i].equals(data.theme)) themeIdx = i;
        }
        data.themesPlayedMask |= (1 << themeIdx);
        data.save();

        startRealtime = SystemClock.uptimeMillis();
        lastTick = startRealtime;
        battleEndAt = startRealtime + BATTLE_LIMIT_MS;
        lastTitleUpdate = 0;
        updateTitle(startRealtime);
        refreshItemBar();

        if (!loopRunning) {
            loopRunning = true;
            handler.post(ticker);
        }
    }

    private final Runnable ticker = new Runnable() {
        @Override
        public void run() {
            if (over || gameView == null || isFinishing()) {
                loopRunning = false;
                return;
            }
            long now = SystemClock.uptimeMillis();
            long dt = now - lastTick;
            lastTick = now;
            if (!paused) {
                applyEffects(now);
                if (battle && bot != null) {
                    bot.update(dt);
                    int atk = bot.takeAttack();
                    if (atk > 0) gameView.engine.addPendingGarbage(atk);
                    gameView.opponentScore = bot.engine.score;
                    gameView.opponentLines = bot.engine.lines;
                    gameView.opponentLevel = bot.engine.level;
                }
                gameView.tick(dt);
                maxComboInGame = Math.max(maxComboInGame, gameView.engine.comboCount);
                if (boardHeight() >= 18) garbageDanger = true;
                if (battle && bot != null && !bot.engine.gameOver
                        && bot.engine.score - gameView.engine.score >= 2000) {
                    deficit2000 = true;
                }
                if (battle && bot != null) checkBattleState(now);
                if (now - lastTitleUpdate >= 500) {
                    lastTitleUpdate = now;
                    updateTitle(now);
                }
            }
            if (!over) handler.postDelayed(this, 16);
            else loopRunning = false;
        }
    };

    private void applyEffects(long now) {
        TetrisEngine e = gameView.engine;
        e.speedMultiplier = now < slowUntil ? 0.5f : 1f;
        e.frozen = now < freezeUntil;
        e.scoreMultiplier = now < doubleUntil ? 2f : 1f;
        e.attackMultiplier = now < attack2Until ? 2f : 1f;
    }

    private int boardHeight() {
        int[][] b = gameView.engine.board;
        for (int r = 0; r < TetrisEngine.ROWS; r++) {
            for (int c = 0; c < TetrisEngine.COLS; c++) {
                if (b[r][c] != TetrisEngine.EMPTY) return TetrisEngine.ROWS - r;
            }
        }
        return 0;
    }

    private boolean isBoardSymmetric(int[][] b) {
        for (int r = 0; r < TetrisEngine.ROWS; r++) {
            for (int c = 0; c < TetrisEngine.COLS / 2; c++) {
                boolean left = b[r][c] != TetrisEngine.EMPTY;
                boolean right = b[r][TetrisEngine.COLS - 1 - c] != TetrisEngine.EMPTY;
                if (left != right) return false;
            }
        }
        return true;
    }

    private void updateTitle(long now) {
        if (titleText == null) return;
        if (battle) {
            long left = Math.max(0, battleEndAt - now);
            titleText.setText(String.format(Locale.US, "对战 · %02d:%02d", left / 60000, (left / 1000) % 60));
        } else {
            titleText.setText("经典模式");
        }
    }

    /* -------------------- 道具 -------------------- */

    private void refreshItemBar() {
        if (itemButtons.isEmpty()) return;
        long now = SystemClock.uptimeMillis();
        for (int i = 0; i < ITEM_ORDER.length; i++) {
            String id = ITEM_ORDER[i];
            Button b = itemButtons.get(id);
            if (b == null) continue;
            int stock = data.getItem(id);
            int used = itemUseCounts[i];
            boolean modeOk = battle || (!"shield".equals(id) && !"attack2".equals(id) && !"time".equals(id));
            boolean cdOk = !("freeze".equals(id) && now < freezeCooldownUntil);
            boolean usable = !over && stock > 0 && used < ITEM_CAPS[i] && modeOk && cdOk;
            String text = ITEM_SHORT[i] + " ×" + stock;
            if (ITEM_CAPS[i] > 1) text += " " + used + "/" + ITEM_CAPS[i];
            b.setText(text);
            b.setEnabled(usable);
            b.setAlpha(usable ? 1f : 0.45f);
        }
    }

    private int itemIndex(String id) {
        for (int i = 0; i < ITEM_ORDER.length; i++) if (ITEM_ORDER[i].equals(id)) return i;
        return -1;
    }

    private void useItem(String id) {
        if (over) return;
        if (paused) {
            Ui.toast(this, "游戏暂停中，无法使用道具");
            return;
        }
        int idx = itemIndex(id);
        if (idx < 0) return;
        if (!battle && ("shield".equals(id) || "attack2".equals(id) || "time".equals(id))) {
            Ui.toast(this, "该道具仅在对战模式可用");
            return;
        }
        long now = SystemClock.uptimeMillis();
        if (itemUseCounts[idx] >= ITEM_CAPS[idx]) {
            Ui.toast(this, "本局使用次数已达上限");
            return;
        }
        if ("freeze".equals(id) && now < freezeCooldownUntil) {
            Ui.toast(this, "冻结器冷却中，请稍候");
            return;
        }
        if (data.getItem(id) <= 0) {
            Ui.toast(this, "道具不足，可在礼包中心或商店获取");
            return;
        }
        if (!data.useItem(id)) {
            Ui.toast(this, "道具不足");
            return;
        }
        itemUseCounts[idx]++;
        data.save();
        TetrisEngine e = gameView.engine;
        switch (id) {
            case "slow":
                slowUntil = now + 30000;
                Ui.toast(this, "减速器生效：30 秒内下落速度减半");
                break;
            case "bomb":
                bombing = true;
                e.bombClear();
                bombing = false;
                gameView.invalidate();
                Ui.toast(this, "清行炸弹：底部 3 行已清除");
                break;
            case "freeze":
                freezeUntil = now + 5000;
                freezeCooldownUntil = now + 10000;
                Ui.toast(this, "冻结器生效：5 秒内停止自动下落");
                break;
            case "double":
                doubleUntil = now + 60000;
                Ui.toast(this, "双倍积分卡生效：60 秒内得分翻倍");
                break;
            case "shield":
                e.shieldCount = Math.max(e.shieldCount, 1);
                Ui.toast(this, "护盾已激活：抵挡下一次干扰攻击");
                break;
            case "attack2":
                attack2Until = now + 30000;
                Ui.toast(this, "干扰加倍器生效：30 秒内干扰行数翻倍");
                break;
            case "time":
                timeBonusMs += 30000;
                battleEndAt += 30000;
                Ui.toast(this, "时间延长器：对战时限 +30 秒");
                break;
            default:
                break;
        }
        AudioFx.get(this).sfx(AudioFx.SFX_BUTTON);
        applyEffects(now);
        refreshItemBar();
    }

    /* -------------------- GameView.GameEvents -------------------- */

    @Override
    public void onLineClear(int lines, int attack) {
        if (bombing) return;
        long now = SystemClock.uptimeMillis();
        lastClearRealtime = now;
        if (firstClearAt < 0) firstClearAt = now - startRealtime;
        if (lines == 4) {
            gameTetris++;
            int t = gameView.engine.currentType;
            if (t >= 1 && t <= 7) tetrisTypeMask |= 1 << (t - 1);
        }
        if (gameView.engine.level >= 30) linesAtMaxSpeedInGame += lines;
        if (battle && bot != null && attack > 0 && !bot.engine.gameOver) {
            bot.addGarbage(attack);
        }
        if (isBoardSymmetric(gameView.engine.board)) symmetryInGame = true;
    }

    @Override
    public void onGameOver() {
        if (over) return;
        long now = SystemClock.uptimeMillis();
        if (battle) checkBattleState(now);
        else finishGame(0);
    }

    @Override
    public void onLevelUp(int level) {
        Ui.toast(this, "升级！Lv." + level + "，下落速度加快");
    }

    private void checkBattleState(long now) {
        if (over || bot == null) return;
        int ps = gameView.engine.score;
        int bs = bot.engine.score;
        boolean pOver = gameView.engine.gameOver;
        boolean bOver = bot.engine.gameOver;
        if (pOver || bOver) {
            if (pOver && bOver) {
                finishGame(ps > bs ? 1 : (ps < bs ? 2 : 3));
            } else if (bOver) {
                finishGame(1);
            } else {
                finishGame(2);
            }
            return;
        }
        if (ps >= 5000 || bs >= 5000) {
            if (ps > bs) {
                finishGame(1);
                return;
            } else if (bs > ps) {
                finishGame(2);
                return;
            }
        }
        if (now >= battleEndAt) {
            finishGame(ps > bs ? 1 : (ps < bs ? 2 : 3));
        }
    }

    private void finishGame(int result) {
        if (over) return;
        over = true;
        paused = true;
        loopRunning = false;
        handler.removeCallbacks(ticker);
        long now = SystemClock.uptimeMillis();
        TetrisEngine e = gameView.engine;
        long duration = Math.max(0, now - startRealtime);
        int lines = e.lines;
        int score = lines > 0 ? e.score : 0;
        boolean won = result == 1;
        int opponentScore = bot != null ? bot.engine.score : 0;

        // 统计
        data.games++;
        if (battle) data.battleGames++;
        data.totalScore += score;
        data.totalLines += lines;
        data.totalTetris += gameTetris;
        data.totalPlayMs += duration;
        boolean newRecord = score > data.highScore;
        data.highScore = Math.max(data.highScore, score);
        if (battle) data.bestBattleScore = Math.max(data.bestBattleScore, score);
        if (score > 0) data.addTopScore(score);
        data.maxCombo = Math.max(data.maxCombo, maxComboInGame);
        data.maxLinesInGame = Math.max(data.maxLinesInGame, lines);
        data.maxHardDropsInGame = Math.max(data.maxHardDropsInGame, e.hardDrops);
        data.maxGameDurationMs = Math.max(data.maxGameDurationMs, (int) Math.min(Integer.MAX_VALUE, duration));
        data.usedPiecesMask |= e.usedPiecesMask;
        data.tetrisPieceMask |= tetrisTypeMask;
        data.linesAtMaxSpeed += linesAtMaxSpeedInGame;
        if (e.lines > 0 && e.misplaceCount == 0) data.precisionGames++;
        if (score == 0) data.zeroScoreGame = true;
        if (firstClearAt >= 0 && firstClearAt <= 10000) data.firstClear10s = true;
        if (symmetryInGame) data.symmetryClear = true;
        if (midnightInGame) data.midnightGame = true;

        if (battle) {
            if (result == 1) {
                data.battleWins++;
                data.currentWinStreak++;
                data.maxWinStreak = Math.max(data.maxWinStreak, data.currentWinStreak);
                data.seasonPoints += 3;
                if (garbageDanger) data.garbageKo = true;
                if (deficit2000) data.comeback2000Win = true;
                if (e.level >= 18) data.reached18Win = true;
                if (lastClearRealtime >= 0 && now - lastClearRealtime <= 3000) data.lastSecondClear = true;
            } else if (result == 2) {
                data.battleLosses++;
                data.currentWinStreak = 0;
                data.seasonPoints += 1;
            } else {
                data.seasonPoints += 1;
            }
        } else {
            if (score >= 5000) {
                data.currentStreak5000++;
                data.bestStreak5000 = Math.max(data.bestStreak5000, data.currentStreak5000);
            } else {
                data.currentStreak5000 = 0;
            }
            if (score >= 10000) {
                data.currentStreak10000++;
                data.bestStreak10000 = Math.max(data.bestStreak10000, data.currentStreak10000);
            } else {
                data.currentStreak10000 = 0;
            }
        }

        int coins = lines == 0 ? 0 : (score < 1000 ? 10 : (score < 3000 ? 20 : (score < 5000 ? 30 : (score < 8000 ? 40 : 50))));
        int expGain;
        if (battle) {
            expGain = result == 1 ? 100 : (result == 3 ? 50 : 30);
        } else {
            expGain = score / 100;
        }
        int levels = data.addExp(expGain);
        data.addCoins(coins);
        data.addGameToTasks(battle, score, lines, gameTetris, won);
        refreshItemBarForEnd();
        data.save();

        StringBuilder msg = new StringBuilder();
        msg.append("本局得分：").append(score).append(newRecord ? "  🎉 新纪录！" : "").append("\n");
        msg.append("消除行数：").append(lines).append("    Tetris：").append(gameTetris).append("\n");
        msg.append("本局等级：Lv.").append(e.level).append("（每消除10行升1级）\n");
        if (lines == 0) msg.append("提示：本局未消除行，不计分、不发金币\n");
        msg.append("用时：").append(formatDuration(duration)).append("\n");
        if (battle) {
            msg.append(result == 1 ? "结果：胜利！" : (result == 3 ? "结果：平局" : "结果：失败"))
                    .append("（对手 ").append(opponentName).append(" ").append(opponentScore).append(" 分）\n");
        }
        msg.append("金币 +").append(coins).append("    经验 +").append(expGain).append("\n");
        if (levels > 0) msg.append("升级啦！当前 Lv.").append(data.level).append("\n");

        final String shareText = "我在《俄罗斯方块》中获得了 " + score + " 分，" + lines + " 行，等级 Lv." + data.level + "！";
        String title;
        if (!battle) title = "游戏结束";
        else if (result == 1) title = "胜利！";
        else if (result == 3) title = "平局";
        else title = "失败";

        resultDialog = new AlertDialog.Builder(this, android.R.style.Theme_Material_Light_Dialog_Alert)
                .setTitle(title)
                .setMessage(msg.toString().trim())
                .setCancelable(false)
                .setPositiveButton("再来一局", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        restartGame();
                    }
                })
                .setNeutralButton("分享成绩", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        shareResult(shareText);
                    }
                })
                .setNegativeButton("退出", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        finish();
                    }
                })
                .show();
        resultShown = true;
    }

    private void refreshItemBarForEnd() {
        for (int i = 0; i < ITEM_ORDER.length; i++) {
            Button b = itemButtons.get(ITEM_ORDER[i]);
            if (b != null) {
                b.setEnabled(false);
                b.setAlpha(0.45f);
            }
        }
    }

    private void shareResult(String text) {
        data.shares++;
        data.save();
        Intent it = new Intent(Intent.ACTION_SEND);
        it.setType("text/plain");
        it.putExtra(Intent.EXTRA_TEXT, text);
        try {
            startActivity(Intent.createChooser(it, "分享成绩"));
        } catch (Throwable e) {
            Ui.toast(this, "无法调起分享");
        }
    }

    private void restartGame() {
        dismissQuietly(resultDialog);
        resultDialog = null;
        over = false;
        resultShown = false;
        paused = false;
        if (battle) {
            startMatching();
        } else {
            startRun();
        }
    }

    private void showPauseDialog() {
        if (over || pauseShowing) return;
        pauseShowing = true;
        paused = true;
        gameView.setPaused(true);
        String msg = "得分：" + gameView.engine.score + "    行数：" + gameView.engine.lines
                + "\n等级：Lv." + gameView.engine.level + "\n\n游戏已暂停，休息一下再继续吧。";
        pauseDialog = new AlertDialog.Builder(this, android.R.style.Theme_Material_Light_Dialog_Alert)
                .setTitle("暂停中")
                .setMessage(msg)
                .setPositiveButton("继续", null)
                .setNeutralButton("重新开始", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        restartGame();
                    }
                })
                .setNegativeButton("退出", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        finish();
                    }
                })
                .setOnDismissListener(new DialogInterface.OnDismissListener() {
                    @Override
                    public void onDismiss(DialogInterface dialog) {
                        pauseShowing = false;
                        wasBackground = false;
                        if (!over && !resultShown && gameView != null) {
                            paused = false;
                            gameView.setPaused(false);
                            lastTick = SystemClock.uptimeMillis();
                            refreshItemBar();
                        }
                    }
                })
                .create();
        pauseDialog.show();
    }

    private static String formatDuration(long ms) {
        long s = Math.max(0, ms / 1000);
        return String.format(Locale.US, "%02d:%02d", s / 60, s % 60);
    }
}
