package com.luojiejiang.tetris;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import java.util.Locale;

/** 数据统计：战绩、消除、时长、最高分记录与成就进度。 */
public class StatsActivity extends BaseActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        initScrollPage();
        content.addView(topBar("统计"), matchWrap());
        build();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (content != null && content.getChildCount() > 1) {
            while (content.getChildCount() > 1) content.removeViewAt(1);
            build();
        }
    }

    private void build() {
        // 概览卡片
        LinearLayout hero = (LinearLayout) card(content);
        LinearLayout row = Ui.row(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        AvatarView av = new AvatarView(this);
        av.setAvatar(data.avatar, data.activeFrame(), theme);
        LinearLayout.LayoutParams ap = new LinearLayout.LayoutParams(pad(64), pad(64));
        ap.setMargins(0, 0, pad(12), 0);
        row.addView(av, ap);
        LinearLayout col = Ui.column(this);
        col.addView(Ui.text(this, data.name, theme.text, 17, true));
        TextView title = Ui.text(this, data.getTitle() + " · Lv." + data.level, theme.gold, 12.5f, true);
        title.setPadding(0, pad(3), 0, pad(3));
        col.addView(title);
        ProgressBar expBar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        int need = Math.max(1, data.expNeeded());
        expBar.setMax(need);
        expBar.setProgress((int) Math.max(0, Math.min((long) need, data.exp)));
        try {
            expBar.setProgressTintList(ColorStateList.valueOf(theme.accent));
            expBar.setProgressBackgroundTintList(ColorStateList.valueOf(theme.grid));
        } catch (Throwable ignored) {
        }
        col.addView(expBar, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, pad(10)));
        TextView exp = Ui.text(this, "经验 " + data.exp + " / " + need, theme.subtext, 11.5f, false);
        exp.setPadding(0, pad(3), 0, 0);
        col.addView(exp);
        row.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        hero.addView(row, matchWrap());

        // 战绩
        content.addView(sectionTitle("对战与战绩"), matchWrap());
        LinearLayout play = (LinearLayout) card(content);
        double winRate = data.battleGames > 0 ? data.battleWins * 100.0 / data.battleGames : 0;
        addKV(play, "游戏总局数", String.valueOf(data.games));
        addKV(play, "对战局数", String.valueOf(data.battleGames));
        addKV(play, "对战胜利 / 失败", data.battleWins + " / " + data.battleLosses);
        addKV(play, "对战胜率", String.format(Locale.US, "%.1f%%", winRate));
        addKV(play, "经典最高分", format(data.highScore));
        addKV(play, "对战最高分", format(data.bestBattleScore));
        addKV(play, "当前连胜 / 最高连胜", data.currentWinStreak + " / " + data.maxWinStreak);
        addKV(play, "累计获得分数", format(data.totalScore));
        addKV(play, "本周累计得分", format(data.weeklyScore));
        addKV(play, "赛季积分", String.valueOf(data.seasonPoints));

        // 消除数据
        content.addView(sectionTitle("消除数据"), matchWrap());
        LinearLayout clear = (LinearLayout) card(content);
        addKV(clear, "累计消除行数", String.valueOf(data.totalLines));
        addKV(clear, "四行消除（Tetris）次数", String.valueOf(data.totalTetris));
        addKV(clear, "最高连击", String.valueOf(data.maxCombo));
        addKV(clear, "单局最多消除行数", String.valueOf(data.maxLinesInGame));
        addKV(clear, "单局最多硬降次数", String.valueOf(data.maxHardDropsInGame));
        addKV(clear, "最高速下落阶段的消除行", String.valueOf(data.linesAtMaxSpeed));
        addKV(clear, "累计使用道次数", String.valueOf(data.totalItemsUsed));
        addKV(clear, "累计游戏时长", formatDuration(data.totalPlayMs));
        addKV(clear, "单局最长时长", formatDuration(data.maxGameDurationMs));
        addKV(clear, "达到 5000 分的连续次数", data.currentStreak5000 + " / 最高 " + data.bestStreak5000);
        addKV(clear, "达到 10000 分的连续次数", data.currentStreak10000 + " / 最高 " + data.bestStreak10000);

        // 收藏与成就
        content.addView(sectionTitle("收藏与成就"), matchWrap());
        LinearLayout coll = (LinearLayout) card(content);
        int completed = 0, claimed = 0;
        for (Achievements.Achievement a : Achievements.ALL) {
            if (Achievements.isCompleted(data, a.id)) completed++;
            if (data.claimedAchievements.contains(a.id)) claimed++;
        }
        addKV(coll, "已达成成就", completed + " / " + Achievements.ALL.size());
        addKV(coll, "已领取成就奖励", claimed + " / " + Achievements.ALL.size());
        addKV(coll, "拥有的方块皮肤", data.ownedSkinCount() + " / " + PlayerData.SKIN_IDS.length);
        addKV(coll, "拥有的头像框", data.ownedFrameCount() + " / " + PlayerData.FRAME_IDS.length);
        addKV(coll, "拥有的背景主题", data.ownedThemeCount() + " / " + PlayerData.THEME_IDS.length);
        LinearLayout collRow = Ui.row(this);
        collRow.setPadding(0, pad(8), 0, 0);
        android.widget.Button lb = Ui.button(this, "查看排行榜", theme.button, theme.buttonText, 12.5f, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(StatsActivity.this, LeaderboardActivity.class));
            }
        });
        android.widget.Button ab = Ui.button(this, "查看成就", theme.grid, theme.text, 12.5f, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(StatsActivity.this, AchievementsActivity.class));
            }
        });
        LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp1.setMargins(0, 0, pad(4), 0);
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp2.setMargins(pad(4), 0, 0, 0);
        collRow.addView(lb, lp1);
        collRow.addView(ab, lp2);
        coll.addView(collRow, matchWrap());

        // 本地最高分记录
        content.addView(sectionTitle("本地最高分记录（前 10）"), matchWrap());
        LinearLayout scores = (LinearLayout) card(content);
        if (data.topScores.isEmpty()) {
            scores.addView(Ui.text(this, "暂无记录，去玩一局经典模式吧！", theme.subtext, 12.5f, false));
        } else {
            int i = 1;
            for (Long s : data.topScores) {
                LinearLayout line = Ui.row(this);
                line.setPadding(0, pad(4), 0, pad(4));
                line.addView(Ui.text(this, "#" + i, i <= 3 ? theme.gold : theme.subtext, 12.5f, true));
                TextView v = Ui.text(this, format(s), theme.text, 12.5f, false);
                v.setGravity(Gravity.RIGHT);
                line.addView(v, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                scores.addView(line, matchWrap());
                i++;
            }
        }

        // 成就说明
        TextView tip = Ui.text(this, "统计口径：仅统计本机存档数据；离线版排行榜与好友数据为模拟展示，重装或清除数据后会重置。",
                theme.subtext, 11.5f, false);
        tip.setLineSpacing(pad(2), 1f);
        tip.setPadding(pad(2), pad(10), pad(2), 0);
        content.addView(tip, matchWrap());
    }

    private void addKV(LinearLayout card, String k, String v) {
        View row = Ui.labelValue(this, k, v, theme.subtext, theme.text, 13f);
        row.setPadding(0, pad(5), 0, pad(5));
        card.addView(row, matchWrap());
    }

    private String format(long v) {
        return String.format(Locale.US, "%,d", v);
    }

    private String formatDuration(long ms) {
        long sec = Math.max(0, ms / 1000);
        long h = sec / 3600;
        long m = (sec % 3600) / 60;
        long s = sec % 60;
        if (h > 0) return h + "小时" + m + "分" + s + "秒";
        if (m > 0) return m + "分" + s + "秒";
        return s + "秒";
    }
}
