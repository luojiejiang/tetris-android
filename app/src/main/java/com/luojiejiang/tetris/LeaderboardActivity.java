package com.luojiejiang.tetris;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** 排行榜：全球榜、好友榜、周榜、赛季榜（离线模拟数据）。 */
public class LeaderboardActivity extends BaseActivity {
    private static final String[] TABS = {"全球榜", "好友榜", "周榜", "赛季榜"};
    private static final String[] DEMO_FRIENDS = {"小方块", "旋转大师", "方块小王子", "T-spin爱好者"};
    private static final String[] DEMO_NAMES = {
            "方块王者", "旋转达人", "T-spin爱好者", "消除大师", "小方块", "旋转大师", "方块小王子",
            "幸运方块", "夜行者", "极速玩家", "星星点灯", "连击狂人", "像素旅人", "云端高手",
            "消行如风", "星河漫游", "极简主义", "俄罗斯之星", "无尽挑战", "一线生机"
    };
    private static final String[] EMOJIS = {"🐱", "🐶", "🐼", "🦊", "🐸", "🐧", "🐨", "🦁", "🐯", "🐰"};
    private static final String[] FRAMES = {"frame_default", "frame_bronze", "frame_silver", "frame_gold",
            "frame_diamond", "frame_fire", "frame_starry"};
    private static final String[] TITLES = {"新手上路", "初出茅庐", "消除爱好者", "消除专家", "消除大师"};

    private int currentTab = 0;
    private LinearLayout tabRow;
    private LinearLayout body;
    private int lastWeeklyRank = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (savedInstanceState != null) currentTab = savedInstanceState.getInt("lb_tab", 0);
        initScrollPage();
        content.addView(topBar("排行榜"), matchWrap());

        tabRow = Ui.row(this);
        tabRow.setPadding(0, pad(6), 0, pad(4));
        content.addView(tabRow, matchWrap());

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
        outState.putInt("lb_tab", currentTab);
    }

    private void rebuildAll() {
        buildTabs();
        rebuildBody();
    }

    private void buildTabs() {
        tabRow.removeAllViews();
        for (int i = 0; i < TABS.length; i++) {
            final int idx = i;
            boolean selected = i == currentTab;
            android.widget.Button b = Ui.button(this, TABS[i],
                    selected ? theme.accent : theme.grid,
                    selected ? 0xFFFFFFFF : theme.text, 13f, null);
            b.setBackground(selected
                    ? Ui.gradient(Ui.lighten(theme.accent, 0.12f), theme.accent, 14, this)
                    : Ui.gradient(Ui.lighten(theme.grid, 0.06f), theme.grid, 14, this));
            b.setPadding(pad(4), pad(8), pad(4), pad(8));
            b.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    AudioFx.get(LeaderboardActivity.this).sfx(AudioFx.SFX_BUTTON);
                    currentTab = idx;
                    rebuildAll();
                }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            lp.setMargins(pad(3), 0, pad(3), 0);
            tabRow.addView(b, lp);
        }
    }

    private static class Entry {
        String name, avatar, frame, title, tier;
        long score;
        int rank;
        boolean me, online;
    }

    private long seed() {
        return System.currentTimeMillis() / 600000L; // 10 分钟一个批次
    }

    private List<Entry> makeList(int tab, int total, long playerScore) {
        List<Entry> list = new ArrayList<>();
        Set<String> used = new HashSet<>();
        long sd = seed();
        int count = tab == 1 ? (data.friends.isEmpty() ? DEMO_FRIENDS.length : data.friends.size()) : total;
        for (int i = 0; i < count; i++) {
            String name;
            if (tab == 1) {
                if (data.friends.isEmpty()) name = DEMO_FRIENDS[i];
                else name = new ArrayList<>(data.friends).get(i);
            } else {
                name = i < DEMO_NAMES.length ? DEMO_NAMES[i] : "玩家" + (i + 1);
            }
            if (used.contains(name) || name.equals(data.name)) continue;
            used.add(name);
            Entry e = new Entry();
            e.name = name;
            int h = Math.abs(name.hashCode());
            e.avatar = EMOJIS[h % EMOJIS.length];
            e.frame = FRAMES[h % FRAMES.length];
            e.title = TITLES[h % TITLES.length];
            if (tab == 1) {
                e.online = ((h + (int) sd) % 3) != 0;
                e.score = 8000 + (h % 9000) + ((sd + i) % 7) * 50;
            } else if (tab == 2) {
                e.score = Math.max(120, 90000 - i * 830 + ((h + (int) sd + i * 17) % 900));
            } else if (tab == 3) {
                e.score = Math.max(10, 1500 - i * 12 + (h % 40));
            } else {
                e.score = Math.max(500, 260000 - i * 2450 + (h % 700));
            }
            list.add(e);
        }
        // 玩家本人
        Entry me = new Entry();
        me.name = data.name;
        me.avatar = data.avatar;
        me.frame = data.activeFrame();
        me.title = data.getTitle();
        me.score = playerScore;
        me.me = true;
        me.online = true;
        list.add(me);

        Collections.sort(list, new Comparator<Entry>() {
            @Override
            public int compare(Entry a, Entry b) {
                return Long.compare(b.score, a.score);
            }
        });
        int n = list.size();
        for (int i = 0; i < n; i++) {
            Entry e = list.get(i);
            e.rank = i + 1;
            double pct = (i + 1) / (double) n;
            if (pct <= 0.01) e.tier = "钻石";
            else if (pct <= 0.06) e.tier = "铂金";
            else if (pct <= 0.21) e.tier = "黄金";
            else if (pct <= 0.56) e.tier = "白银";
            else e.tier = "青铜";
        }
        return list;
    }

    private void rebuildBody() {
        body.removeAllViews();
        long playerScore;
        if (currentTab == 2) playerScore = data.weeklyScore;
        else if (currentTab == 3) playerScore = data.seasonPoints;
        else playerScore = data.highScore;

        List<Entry> list = makeList(currentTab, 100, playerScore);
        Entry me = null;
        for (Entry e : list) if (e.me) me = e;
        if (me == null) return;

        if (currentTab == 2) lastWeeklyRank = me.rank;

        LinearLayout info = (LinearLayout) card(body);
        String infoText;
        if (currentTab == 0) {
            infoText = "统计范围：所有注册玩家 · 排序依据：历史最高分 · 显示前100名 · 永久不重置\n"
                    + "我的最高分：" + format(me.score) + " · 当前排名：#" + me.rank + "（离线模拟，实时更新）";
        } else if (currentTab == 1) {
            infoText = "统计范围：已添加的好友 · 排序依据：历史最高分 · 显示在线状态，可发送挑战邀请\n"
                    + "好友数量：" + (data.friends.isEmpty() ? DEMO_FRIENDS.length : data.friends.size())
                    + " · 我的最高分：" + format(me.score) + " · 好友榜排名：#" + me.rank;
        } else if (currentTab == 2) {
            infoText = "统计范围：所有玩家 · 排序依据：本周累计得分 · 每小时更新 · 每周一 00:00 重置\n"
                    + "我的本周得分：" + format(me.score) + " · 当前排名：#" + me.rank
                    + " · 前10名：7天专属头像框 · 前100名：金币奖励";
        } else {
            infoText = "统计范围：所有玩家 · 排序依据：赛季积分（胜+3，败+1） · 每3个月一个赛季\n"
                    + "段位分布：钻石 1% / 铂金 5% / 黄金 15% / 白银 35% / 青铜其余\n"
                    + "我的赛季积分：" + me.score + " · 当前段位：" + me.tier + "（# " + me.rank + "）";
        }
        TextView it = Ui.text(this, infoText, theme.text, 12, false);
        it.setLineSpacing(pad(3), 1f);
        info.addView(it, matchWrap());

        if (currentTab == 2) {
            final boolean claimed = PlayerData.weekKey().equals(data.weeklyRewardWeek);
            android.widget.Button claim = Ui.button(this, claimed ? "本周奖励已领取" : "领取周榜奖励（模拟）",
                    claimed ? theme.grid : theme.gold, claimed ? theme.subtext : 0xFF201A00, 12.5f, new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            if (claimed) {
                                Ui.toast(LeaderboardActivity.this, "本周奖励已领取");
                                return;
                            }
                            int rank = lastWeeklyRank;
                            if (rank <= 0) return;
                            StringBuilder sb = new StringBuilder();
                            if (rank <= 10) {
                                data.ownedFrames.add("frame_weekly");
                                data.weeklyFrameUntil = System.currentTimeMillis() + 7L * 24 * 3600 * 1000;
                                data.frame = "frame_weekly";
                                data.addCoins(200);
                                sb.append("周榜前10：获得 7 天专属头像框 + 200 金币");
                            } else if (rank <= 100) {
                                data.addCoins(100);
                                sb.append("周榜前100：获得 100 金币");
                            } else {
                                data.addCoins(20);
                                sb.append("未进入前100：获得参与奖励 20 金币");
                            }
                            data.weeklyRewardWeek = PlayerData.weekKey();
                            data.save();
                            AudioFx.get(LeaderboardActivity.this).sfx(AudioFx.SFX_WIN);
                            Ui.toast(LeaderboardActivity.this, sb.toString());
                            rebuildAll();
                        }
                    });
            claim.setEnabled(!claimed);
            LinearLayout.LayoutParams clp = matchWrap();
            clp.setMargins(0, pad(8), 0, 0);
            info.addView(claim, clp);
        }

        if (currentTab == 3) {
            TextView rewards = Ui.text(this, "赛季奖励：钻石段位=限定皮肤+大量金币+专属称号；铂金段位=限定头像框+金币；黄金段位=金币+经验加成；白银/青铜=参与奖励。（离线演示）",
                    theme.gold, 11.5f, false);
            rewards.setLineSpacing(pad(3), 1f);
            rewards.setPadding(0, pad(8), 0, 0);
            info.addView(rewards, matchWrap());
        }

        if (currentTab == 2 || currentTab == 3) {
            final String week = PlayerData.weekKey();
            final String season = PlayerData.seasonKey();
            boolean noted = currentTab == 2
                    ? week.equals(data.weeklyRewardWeek)
                    : "1".equals(prefsNote(season));
            if (!noted) {
                // 无真实后台，仅记录一次查看提示；奖励领取由按钮/结算触发
            }
        }

        // 如果玩家在100名之外，单独显示本人
        if (me.rank > 100 && currentTab != 1) {
            body.addView(buildRow(me, false), matchWrap());
            TextView sep = Ui.text(this, "— 前 100 名 —", theme.subtext, 12, false);
            sep.setGravity(Gravity.CENTER);
            sep.setPadding(0, pad(8), 0, pad(4));
            body.addView(sep, matchWrap());
        }
        for (Entry e : list) {
            if (e.rank > 100 && currentTab != 1) continue;
            body.addView(buildRow(e, currentTab == 1), matchWrap());
        }
        body.addView(Ui.spacer(this, 12), matchWrap());
    }

    private String prefsNote(String s) {
        return "";
    }

    private View buildRow(final Entry e, final boolean challenge) {
        LinearLayout row = Ui.row(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(pad(10), pad(7), pad(10), pad(7));
        row.setBackground(Ui.round(e.me ? Ui.lighten(theme.surface, 0.08f) : theme.surface, 12,
                e.me ? theme.accent : theme.grid, e.me ? 1.4f : 1f, this));

        TextView rank = Ui.text(this, String.valueOf(e.rank), e.rank <= 3 ? theme.gold : theme.subtext, 14, true);
        rank.setGravity(Gravity.CENTER);
        row.addView(rank, new LinearLayout.LayoutParams(pad(30), ViewGroup.LayoutParams.WRAP_CONTENT));

        AvatarView av = new AvatarView(this);
        av.setAvatar(e.avatar, e.frame, theme);
        LinearLayout.LayoutParams ap = new LinearLayout.LayoutParams(pad(40), pad(40));
        ap.setMargins(pad(6), 0, pad(8), 0);
        row.addView(av, ap);

        LinearLayout mid = Ui.column(this);
        LinearLayout nameRow = Ui.row(this);
        nameRow.setGravity(Gravity.CENTER_VERTICAL);
        nameRow.addView(Ui.text(this, e.name + (e.me ? "（我）" : ""), theme.text, 13.5f, true));
        if (e.me) {
            TextView meBadge = Ui.badge(this, "我", theme.accent);
            LinearLayout.LayoutParams mbp = wrapWrap();
            mbp.setMargins(pad(5), 0, 0, 0);
            nameRow.addView(meBadge, mbp);
        }
        mid.addView(nameRow, matchWrap());
        String sub;
        if (currentTab == 1) {
            sub = (e.online ? "● 在线" : "○ 离线") + " · " + e.title;
        } else if (currentTab == 3) {
            sub = e.tier + "段位 · " + e.title;
        } else {
            sub = e.title;
        }
        TextView st = Ui.text(this, sub, currentTab == 1 ? (e.online ? 0xFF66BB6A : theme.subtext) : theme.subtext, 11.5f, false);
        st.setPadding(0, pad(2), 0, 0);
        mid.addView(st, matchWrap());
        LinearLayout.LayoutParams mp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        row.addView(mid, mp);

        if (challenge) {
            android.widget.Button b = Ui.button(this, e.me ? "我" : "挑战",
                    e.me || !e.online ? theme.grid : theme.button,
                    e.me || !e.online ? theme.subtext : theme.buttonText, 11.5f, null);
            b.setEnabled(!e.me && e.online);
            b.setPadding(pad(8), pad(5), pad(8), pad(5));
            b.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent it = new Intent(LeaderboardActivity.this, GameActivity.class);
                    it.putExtra(GameActivity.EXTRA_MODE, "battle");
                    it.putExtra(GameActivity.EXTRA_OPPONENT, e.name);
                    startActivity(it);
                }
            });
            row.addView(b);
        } else {
            TextView score = Ui.text(this, format(e.score), theme.gold, 14, true);
            row.addView(score);
        }
        return row;
    }

    private String format(long v) {
        return String.format(Locale.US, "%,d", v);
    }
}
