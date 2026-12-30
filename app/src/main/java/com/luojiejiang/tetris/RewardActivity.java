package com.luojiejiang.tetris;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

/** 礼包中心：七日登录奖励、每日任务、激励广告奖励。 */
public class RewardActivity extends BaseActivity {
    private static final String[] TASK_NAMES = {
            "完成 1 局经典模式", "完成 3 局任意模式", "对战模式胜利 1 次",
            "累计消除 50 行", "完成 1 次四行消除", "单局得分达到 5000", "完成全部每日任务"
    };
    private static final int[] TASK_TARGETS = {1, 3, 1, 50, 1, 1, 6};
    private static final String[] TASK_REWARDS = {
            "金币 50", "金币 80", "金币 100", "金币 120", "金币 80", "金币 150", "钻石 20"
    };
    private static final long[] TASK_COINS = {50, 80, 100, 120, 80, 150, 0};

    private LinearLayout body;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        initScrollPage();
        content.addView(topBar("礼包中心"), matchWrap());
        body = Ui.column(this);
        content.addView(body, matchWrap());
        rebuild();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (body != null) rebuild();
    }

    private void rebuild() {
        body.removeAllViews();
        buildLoginCard();
        buildTasksCard();
        buildAdCard();

        LinearLayout shopCard = (LinearLayout) card(body);
        shopCard.addView(Ui.text(this, "🛒 商店礼包", theme.text, 15, true), matchWrap());
        TextView st = Ui.text(this, "新手礼包、进阶礼包、豪华礼包、赛季礼包以及皮肤/边框/主题都在商店中。", theme.subtext, 12, false);
        st.setPadding(0, pad(5), 0, pad(8));
        st.setLineSpacing(pad(2), 1f);
        shopCard.addView(st, matchWrap());
        android.widget.Button go = Ui.button(this, "前往商店", theme.button, theme.buttonText, 13, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(RewardActivity.this, ShopActivity.class));
            }
        });
        shopCard.addView(go, matchWrap());
        body.addView(Ui.spacer(this, 12), matchWrap());
    }

    private void buildLoginCard() {
        LinearLayout c = (LinearLayout) card(body);
        c.addView(Ui.text(this, "📅 每日登录奖励（7天循环）", theme.gold, 15, true), matchWrap());

        boolean todayClaimed = PlayerData.today().equals(data.lastLoginDate);
        boolean continued = PlayerData.yesterday().equals(data.lastLoginDate);
        int claimedDays;
        int currentDay;
        if (todayClaimed) {
            claimedDays = Math.max(1, data.loginStreak);
            currentDay = 0;
        } else if (continued) {
            if (data.loginStreak >= 7) {
                claimedDays = 0;
                currentDay = 1;
            } else {
                claimedDays = data.loginStreak;
                currentDay = data.loginStreak + 1;
            }
        } else {
            claimedDays = 0;
            currentDay = 1;
        }
        String streakText = todayClaimed
                ? "已连续登录 " + data.loginStreak + " 天，今日奖励已领取。"
                : (continued ? "已连续登录 " + data.loginStreak + " 天，今天可领取第 " + currentDay + " 天奖励。"
                : "连续登录已中断，今天从第 1 天重新开始。");
        TextView info = Ui.text(this, streakText, theme.subtext, 12, false);
        info.setPadding(0, pad(5), 0, pad(8));
        info.setLineSpacing(pad(2), 1f);
        c.addView(info, matchWrap());

        for (int rowStart = 1; rowStart <= 7; rowStart += 4) {
            LinearLayout row = Ui.row(this);
            for (int d = rowStart; d < rowStart + 4; d++) {
                if (d > 7) {
                    View empty = new View(this);
                    LinearLayout.LayoutParams ep = new LinearLayout.LayoutParams(0, 1, 1f);
                    ep.setMargins(pad(3), pad(3), pad(3), pad(3));
                    row.addView(empty, ep);
                    continue;
                }
                final int day = d;
                boolean claimed = day <= claimedDays;
                boolean available = day == currentDay;
                LinearLayout cell = Ui.column(this);
                cell.setPadding(pad(6), pad(7), pad(6), pad(7));
                cell.setGravity(Gravity.CENTER);
                int bg = claimed ? Ui.darken(theme.surface, 0.25f) : theme.surface;
                cell.setBackground(Ui.round(bg, 10, available ? theme.accent : theme.grid, available ? 1.5f : 1f, this));
                cell.addView(Ui.text(this, "第" + day + "天", available ? theme.accent : (claimed ? theme.subtext : theme.text), 12, true));
                TextView rw = Ui.text(this, PlayerData.streakRewardText(day), claimed ? theme.subtext : theme.text, 10.5f, false);
                rw.setGravity(Gravity.CENTER);
                rw.setPadding(0, pad(3), 0, 0);
                rw.setMaxLines(2);
                cell.addView(rw, matchWrap());
                TextView st = Ui.text(this, claimed ? "✓ 已领取" : (available ? "可领取" : "未到"), claimed ? theme.subtext : (available ? theme.gold : theme.subtext), 10.5f, true);
                st.setPadding(0, pad(3), 0, 0);
                cell.addView(st);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                lp.setMargins(pad(3), pad(3), pad(3), pad(3));
                row.addView(cell, lp);
            }
            c.addView(row, matchWrap());
        }

        android.widget.Button btn = Ui.button(this, todayClaimed ? "今日登录奖励已领取" : "领取今日登录奖励（第" + currentDay + "天）",
                todayClaimed ? theme.grid : theme.button, todayClaimed ? theme.subtext : theme.buttonText, 13, new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        String msg = data.claimDaily();
                        if (msg == null) {
                            Ui.toast(RewardActivity.this, "今日登录奖励已领取");
                        } else {
                            AudioFx.get(RewardActivity.this).sfx(AudioFx.SFX_WIN);
                            Ui.toast(RewardActivity.this, msg);
                        }
                        rebuild();
                    }
                });
        btn.setEnabled(!todayClaimed);
        LinearLayout.LayoutParams bp = matchWrap();
        bp.setMargins(0, pad(10), 0, 0);
        c.addView(btn, bp);
    }

    private int taskProgress(int index) {
        switch (index) {
            case 0:
                return Math.min(1, data.taskClassicGames);
            case 1:
                return Math.min(3, data.taskAnyGames);
            case 2:
                return Math.min(1, data.taskWins);
            case 3:
                return Math.min(50, data.taskLines);
            case 4:
                return Math.min(1, data.taskTetris);
            case 5:
                return Math.min(1, data.taskReached5000);
            default:
                int n = 0;
                for (int i = 0; i < 6; i++) if (taskProgress(i) >= TASK_TARGETS[i]) n++;
                return n;
        }
    }

    private boolean taskClaimed(int index) {
        return (data.taskClaimedMask & (1 << index)) != 0;
    }

    private boolean canClaimTask(int index) {
        return !taskClaimed(index) && taskProgress(index) >= TASK_TARGETS[index];
    }

    private int claimTask(int index) {
        if (!canClaimTask(index)) return 0;
        data.taskClaimedMask |= (1 << index);
        if (index == 6) data.addDiamonds(20);
        else data.addCoins(TASK_COINS[index]);
        return 1;
    }

    private void buildTasksCard() {
        LinearLayout c = (LinearLayout) card(body);
        LinearLayout top = Ui.row(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.addView(Ui.text(this, "📋 每日任务", theme.gold, 15, true), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        top.addView(Ui.text(this, "每日 0 点重置", theme.subtext, 11.5f, false));
        c.addView(top, matchWrap());

        int claimable = 0;
        for (int i = 0; i < 7; i++) if (canClaimTask(i)) claimable++;
        if (claimable > 0) {
            android.widget.Button all = Ui.button(this, "一键领取已完成任务（" + claimable + "）", theme.button, theme.buttonText, 12.5f, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    int n = 0;
                    for (int i = 0; i < 7; i++) n += claimTask(i);
                    data.save();
                    AudioFx.get(RewardActivity.this).sfx(AudioFx.SFX_WIN);
                    Ui.toast(RewardActivity.this, "已领取 " + n + " 个每日任务奖励");
                    rebuild();
                }
            });
            LinearLayout.LayoutParams ap = matchWrap();
            ap.setMargins(0, pad(8), 0, pad(2));
            c.addView(all, ap);
        }

        for (int i = 0; i < 7; i++) {
            final int idx = i;
            LinearLayout row = Ui.row(this);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(0, pad(9), 0, pad(9));
            if (i > 0) {
                View div = new View(this);
                div.setBackgroundColor(theme.grid);
                LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1);
                c.addView(div, dlp);
            }
            LinearLayout mid = Ui.column(this);
            mid.addView(Ui.text(this, TASK_NAMES[i], theme.text, 13.5f, false));
            int progress = taskProgress(i);
            String sub = i == 6
                    ? "进度 " + progress + "/6 · 奖励：" + TASK_REWARDS[i]
                    : "进度 " + progress + "/" + TASK_TARGETS[i] + " · 奖励：" + TASK_REWARDS[i];
            TextView st = Ui.text(this, sub, theme.subtext, 11.5f, false);
            st.setPadding(0, pad(3), 0, 0);
            mid.addView(st);
            row.addView(mid, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            if (taskClaimed(i)) {
                row.addView(Ui.badge(this, "已领取", theme.subtext));
            } else {
                boolean ok = canClaimTask(i);
                android.widget.Button b = Ui.button(this, "领取", ok ? theme.button : theme.grid,
                        ok ? theme.buttonText : theme.subtext, 12.5f, new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                if (claimTask(idx) == 0) {
                                    Ui.toast(RewardActivity.this, "任务尚未完成或奖励已领取");
                                    return;
                                }
                                data.save();
                                AudioFx.get(RewardActivity.this).sfx(AudioFx.SFX_WIN);
                                Ui.toast(RewardActivity.this, "已领取：" + TASK_REWARDS[idx]);
                                rebuild();
                            }
                        });
                b.setEnabled(ok);
                b.setPadding(pad(12), pad(5), pad(12), pad(5));
                row.addView(b);
            }
            c.addView(row, matchWrap());
        }
    }

    private void buildAdCard() {
        LinearLayout c = (LinearLayout) card(body);
        c.addView(Ui.text(this, "📺 激励广告（离线模拟）", theme.gold, 15, true), matchWrap());
        TextView note = Ui.text(this, "离线版不加载真实广告；点击模拟观看后直接发放奖励。每日 0 点重置次数。", theme.subtext, 12, false);
        note.setPadding(0, pad(5), 0, pad(8));
        note.setLineSpacing(pad(2), 1f);
        c.addView(note, matchWrap());

        final int coinRemain = Math.max(0, 5 - data.adCoins);
        final int gemRemain = Math.max(0, 1 - data.adDiamonds);

        LinearLayout coinRow = Ui.row(this);
        coinRow.setGravity(Gravity.CENTER_VERTICAL);
        coinRow.addView(Ui.text(this, "观看广告得 100 金币（今日剩余 " + coinRemain + "/5）", theme.text, 13, false),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        android.widget.Button cb = Ui.button(this, coinRemain > 0 ? "观看" : "已达上限",
                coinRemain > 0 ? theme.button : theme.grid, coinRemain > 0 ? theme.buttonText : theme.subtext, 12.5f, null);
        cb.setEnabled(coinRemain > 0);
        cb.setPadding(pad(12), pad(5), pad(12), pad(5));
        cb.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (data.adCoins >= 5) return;
                Ui.confirm(RewardActivity.this, "模拟观看广告", "模拟观看 1 次广告，领取 100 金币？", new android.content.DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(android.content.DialogInterface dialog, int which) {
                        data.adCoins++;
                        data.addCoins(100);
                        data.save();
                        AudioFx.get(RewardActivity.this).sfx(AudioFx.SFX_WIN);
                        Ui.toast(RewardActivity.this, "已领取 100 金币（模拟广告）");
                        rebuild();
                    }
                });
            }
        });
        coinRow.addView(cb);
        c.addView(coinRow, matchWrap());

        LinearLayout gemRow = Ui.row(this);
        gemRow.setGravity(Gravity.CENTER_VERTICAL);
        gemRow.setPadding(0, pad(8), 0, 0);
        gemRow.addView(Ui.text(this, "观看广告得 10 钻石（今日剩余 " + gemRemain + "/1）", theme.text, 13, false),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        android.widget.Button gb = Ui.button(this, gemRemain > 0 ? "观看" : "已达上限",
                gemRemain > 0 ? theme.button : theme.grid, gemRemain > 0 ? theme.buttonText : theme.subtext, 12.5f, null);
        gb.setEnabled(gemRemain > 0);
        gb.setPadding(pad(12), pad(5), pad(12), pad(5));
        gb.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (data.adDiamonds >= 1) return;
                Ui.confirm(RewardActivity.this, "模拟观看广告", "模拟观看 1 次广告，领取 10 钻石？", new android.content.DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(android.content.DialogInterface dialog, int which) {
                        data.adDiamonds++;
                        data.addDiamonds(10);
                        data.save();
                        AudioFx.get(RewardActivity.this).sfx(AudioFx.SFX_WIN);
                        Ui.toast(RewardActivity.this, "已领取 10 钻石（模拟广告）");
                        rebuild();
                    }
                });
            }
        });
        gemRow.addView(gb);
        c.addView(gemRow, matchWrap());
    }
}
