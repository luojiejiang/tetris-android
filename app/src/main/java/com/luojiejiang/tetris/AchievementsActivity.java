package com.luojiejiang.tetris;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/** 成就：78 项，按分类展示进度并领取奖励。 */
public class AchievementsActivity extends BaseActivity {
    private static final String[] CAT_CODES = {"", "A", "B", "C", "D", "E", "F", "G", "H"};
    private String currentCat = "";
    private LinearLayout tabHolder;
    private LinearLayout body;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (savedInstanceState != null) currentCat = savedInstanceState.getString("ach_cat", "");
        initScrollPage();
        content.addView(topBar("成就"), matchWrap());
        tabHolder = Ui.column(this);
        content.addView(tabHolder, matchWrap());
        body = Ui.column(this);
        content.addView(body, matchWrap());
        rebuildAll();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (body != null) rebuildAll();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("ach_cat", currentCat);
    }

    private void rebuildAll() {
        buildTabs();
        rebuildBody();
    }

    private void buildTabs() {
        tabHolder.removeAllViews();
        HorizontalScrollView hsv = new HorizontalScrollView(this);
        hsv.setHorizontalScrollBarEnabled(false);
        LinearLayout row = Ui.row(this);
        row.setPadding(0, pad(6), 0, pad(4));
        for (int i = 0; i < CAT_CODES.length; i++) {
            final String code = CAT_CODES[i];
            boolean selected = code.equals(currentCat);
            String label = code.isEmpty() ? "全部" : code + "·" + Achievements.categoryName(code.charAt(0));
            android.widget.Button b = Ui.button(this, label,
                    selected ? theme.accent : theme.grid,
                    selected ? 0xFFFFFFFF : theme.text, 12.5f, null);
            b.setBackground(selected
                    ? Ui.gradient(Ui.lighten(theme.accent, 0.12f), theme.accent, 14, this)
                    : Ui.gradient(Ui.lighten(theme.grid, 0.06f), theme.grid, 14, this));
            b.setPadding(pad(10), pad(7), pad(10), pad(7));
            b.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    AudioFx.get(AchievementsActivity.this).sfx(AudioFx.SFX_BUTTON);
                    currentCat = code;
                    rebuildAll();
                }
            });
            LinearLayout.LayoutParams lp = wrapWrap();
            lp.setMargins(0, 0, pad(6), 0);
            row.addView(b, lp);
        }
        hsv.addView(row, new HorizontalScrollView.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        tabHolder.addView(hsv, matchWrap());
    }

    private void rebuildBody() {
        body.removeAllViews();
        int completed = 0, claimed = 0, claimable = 0;
        for (Achievements.Achievement a : Achievements.ALL) {
            if (Achievements.isCompleted(data, a.id)) completed++;
            if (data.claimedAchievements.contains(a.id)) claimed++;
            if (Achievements.isCompleted(data, a.id) && !data.claimedAchievements.contains(a.id)) claimable++;
        }

        LinearLayout sum = (LinearLayout) card(body);
        sum.addView(Ui.text(this, "🏆 成就进度 " + completed + " / " + Achievements.ALL.size()
                + " · 已领取 " + claimed, theme.gold, 15, true), matchWrap());
        TextView tip = Ui.text(this, "新达成的成就将在主界面自动发放奖励，并播报至世界频道；也可以在这里手动领取。"
                        + (claimable > 0 ? " 当前有 " + claimable + " 个奖励待领取。" : ""),
                theme.subtext, 12, false);
        tip.setLineSpacing(pad(2), 1f);
        tip.setPadding(0, pad(6), 0, 0);
        sum.addView(tip, matchWrap());
        if (claimable > 0) {
            android.widget.Button all = Ui.button(this, "一键领取全部奖励（" + claimable + "）", theme.button, theme.buttonText, 13, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    int n = 0;
                    for (Achievements.Achievement a : new ArrayList<>(Achievements.ALL)) {
                        if (Achievements.isCompleted(data, a.id) && !data.claimedAchievements.contains(a.id)) {
                            Achievements.Achievement got = Achievements.claim(data, a.id);
                            if (got != null) {
                                n++;
                                ChatStore.get(AchievementsActivity.this).addAchievementBroadcast(data.name, a.name);
                            }
                        }
                    }
                    AudioFx.get(AchievementsActivity.this).sfx(AudioFx.SFX_WIN);
                    Ui.toast(AchievementsActivity.this, "已领取 " + n + " 个成就奖励");
                    rebuildAll();
                }
            });
            LinearLayout.LayoutParams p = matchWrap();
            p.setMargins(0, pad(10), 0, 0);
            sum.addView(all, p);
        }

        String lastCat = null;
        for (Achievements.Achievement a : Achievements.ALL) {
            if (!currentCat.isEmpty() && !a.id.startsWith(currentCat)) continue;
            String catCode = a.id.substring(0, 1);
            if (currentCat.isEmpty() && !catCode.equals(lastCat)) {
                lastCat = catCode;
                body.addView(sectionTitle(catCode + " · " + Achievements.categoryName(a.id.charAt(0))), matchWrap());
            }
            addAchievement(a);
        }
        body.addView(Ui.spacer(this, 12), matchWrap());
    }

    private int rarityColor(String rarity) {
        if ("稀有".equals(rarity)) return 0xFF4FA3FF;
        if ("史诗".equals(rarity)) return 0xFFB57BFF;
        if ("传说".equals(rarity)) return 0xFFFFB300;
        return theme.subtext;
    }

    private void addAchievement(final Achievements.Achievement a) {
        boolean completed = Achievements.isCompleted(data, a.id);
        boolean claimed = data.claimedAchievements.contains(a.id);
        boolean hidden = a.id.startsWith("H") && !completed;

        LinearLayout c = (LinearLayout) card(body);
        LinearLayout top = Ui.row(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.addView(Ui.text(this, hidden ? "？？？" : a.name, theme.text, 15, true),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        top.addView(Ui.badge(this, hidden ? "隐藏" : a.rarity, hidden ? theme.subtext : rarityColor(a.rarity)));
        c.addView(top, matchWrap());

        TextView cond = Ui.text(this, hidden ? "隐藏成就：达成后自动揭晓条件与奖励。" : a.condition, theme.subtext, 12, false);
        cond.setPadding(0, pad(5), 0, pad(5));
        cond.setLineSpacing(pad(2), 1f);
        c.addView(cond, matchWrap());

        if (!hidden) {
            int[] p = Achievements.progress(data, a.id);
            int cur = Math.max(0, Math.min(p[0], Math.max(1, p[1])));
            int target = Math.max(1, p[1]);
            LinearLayout progRow = Ui.row(this);
            progRow.setGravity(Gravity.CENTER_VERTICAL);
            ProgressBar bar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
            bar.setMax(target);
            bar.setProgress(cur);
            try {
                bar.setProgressTintList(ColorStateList.valueOf(completed ? theme.gold : theme.accent));
                bar.setProgressBackgroundTintList(ColorStateList.valueOf(theme.grid));
            } catch (Throwable ignored) {
            }
            progRow.addView(bar, new LinearLayout.LayoutParams(0, pad(10), 1f));
            TextView pt = Ui.text(this, Achievements.progressText(data, a.id), completed ? theme.gold : theme.subtext, 11.5f, false);
            pt.setPadding(pad(8), 0, 0, 0);
            progRow.addView(pt);
            c.addView(progRow, matchWrap());
        }

        LinearLayout bottom = Ui.row(this);
        bottom.setGravity(Gravity.CENTER_VERTICAL);
        bottom.setPadding(0, pad(8), 0, 0);
        bottom.addView(Ui.text(this, hidden ? "奖励：达成后揭晓" : "奖励：" + a.rewardText(),
                theme.gold, 12, false), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        if (claimed) {
            bottom.addView(Ui.badge(this, "已领取", theme.subtext));
        } else if (completed) {
            android.widget.Button claim = Ui.button(this, "领取", theme.button, theme.buttonText, 12.5f, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Achievements.Achievement got = Achievements.claim(data, a.id);
                    if (got != null) {
                        AudioFx.get(AchievementsActivity.this).sfx(AudioFx.SFX_WIN);
                        ChatStore.get(AchievementsActivity.this).addAchievementBroadcast(data.name, a.name);
                        Ui.toast(AchievementsActivity.this, "已领取：" + a.rewardText());
                        rebuildAll();
                    }
                }
            });
            claim.setPadding(pad(14), pad(6), pad(14), pad(6));
            bottom.addView(claim);
        } else {
            bottom.addView(Ui.badge(this, "进行中", theme.subtext));
        }
        c.addView(bottom, matchWrap());
    }
}
