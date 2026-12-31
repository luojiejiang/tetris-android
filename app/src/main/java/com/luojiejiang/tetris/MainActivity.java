package com.luojiejiang.tetris;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/** 主界面：个人资料、模式入口、聊天预览与底部导航。 */
public class MainActivity extends BaseActivity {
    private Dialog profileDialog;
    private Dialog avatarDialog;
    private int claimableAchievements = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (isFinishing()) return;
        if (!data.theme.equals(boundTheme)) return;
        if (PlayerData.isHoliday() && !data.holidayLogin) {
            data.holidayLogin = true;
            data.save();
        }
        notifyAchievements();
        buildUi();
    }

    private void notifyAchievements() {
        List<Achievements.Achievement> newly = Achievements.takeNewlyCompleted(data);
        if (newly.isEmpty()) return;
        StringBuilder sb = new StringBuilder("恭喜达成新的成就，奖励已发放：\n\n");
        for (Achievements.Achievement a : newly) {
            Achievements.Achievement claimed = Achievements.claim(data, a.id);
            if (claimed != null) ChatStore.get(this).addAchievementBroadcast(data.name, a.name);
            sb.append("🏆 ").append(a.name).append("\n").append(a.condition)
                    .append("\n奖励：").append(a.rewardText()).append("\n\n");
        }
        Ui.alert(this, "成就达成", sb.toString().trim());
    }

    private void buildUi() {
        data.load();
        claimableAchievements = 0;
        for (Achievements.Achievement a : Achievements.ALL) {
            if (Achievements.isCompleted(data, a.id) && !data.claimedAchievements.contains(a.id)) claimableAchievements++;
        }
        LinearLayout root = Ui.column(this);
        root.setBackgroundColor(theme.bg);

        ScrollView sv = new ScrollView(this);
        sv.setFillViewport(true);
        sv.setBackgroundColor(theme.bg);
        content = Ui.column(this);
        content.setPadding(pad(16), pad(8), pad(16), pad(16));
        sv.addView(content, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(sv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        root.addView(bottomBar());
        setContentView(root);

        buildProfileRow();

        // 每日登录提示
        if (!PlayerData.today().equals(data.lastLoginDate)) {
            LinearLayout c = (LinearLayout) card(content);
            TextView t = Ui.text(this, "🎁 今日登录奖励待领取 · 点击前往礼包中心", theme.gold, 13.5f, true);
            t.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    AudioFx.get(MainActivity.this).sfx(AudioFx.SFX_BUTTON);
                    startActivity(new Intent(MainActivity.this, RewardActivity.class));
                }
            });
            c.addView(t);
        }

        content.addView(sectionTitle("开始游戏"));

        // 经典模式
        LinearLayout classic = (LinearLayout) card(content);
        LinearLayout classicTop = Ui.row(this);
        classicTop.setGravity(Gravity.CENTER_VERTICAL);
        classicTop.addView(Ui.text(this, "🎮 经典模式", theme.text, 18, true), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        classicTop.addView(Ui.badge(this, "最高分 " + data.highScore, data.highScore > 0 ? theme.gold : theme.subtext));
        classic.addView(classicTop, matchWrap());
        TextView classicDesc = Ui.text(this, "标准 10×20 玩法，7 种方块与 7-bag 随机，冲击最高分", theme.subtext, 12, false);
        classicDesc.setPadding(0, pad(6), 0, pad(10));
        classic.addView(classicDesc);
        Button startClassic = Ui.button(this, "开始经典", theme.button, 0xFFFFFFFF, 15, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AudioFx.get(MainActivity.this).sfx(AudioFx.SFX_BUTTON);
                startActivity(new Intent(MainActivity.this, GameActivity.class).putExtra("mode", "classic"));
            }
        });
        classic.addView(startClassic, matchWrap());

        // 对战模式
        LinearLayout battle = (LinearLayout) card(content);
        LinearLayout battleTop = Ui.row(this);
        battleTop.setGravity(Gravity.CENTER_VERTICAL);
        battleTop.addView(Ui.text(this, "⚔️ 对战模式", theme.text, 18, true), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        battleTop.addView(Ui.badge(this, "胜 " + data.battleWins + " / 负 " + data.battleLosses, theme.accent));
        battle.addView(battleTop, matchWrap());
        TextView battleDesc = Ui.text(this, "与水平相近的电脑对手实时对战，消除行可向对手投掷干扰行", theme.subtext, 12, false);
        battleDesc.setPadding(0, pad(6), 0, pad(10));
        battle.addView(battleDesc);
        Button startBattle = Ui.button(this, "开始对战", theme.accent2, 0xFFFFFFFF, 15, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AudioFx.get(MainActivity.this).sfx(AudioFx.SFX_BUTTON);
                startActivity(new Intent(MainActivity.this, GameActivity.class).putExtra("mode", "battle"));
            }
        });
        battle.addView(startBattle, matchWrap());

        // 敬请期待
        LinearLayout coming = Ui.row(this);
        coming.addView(comingSoon("⚡ 极速挑战", "敬请期待"), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout.LayoutParams gap = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        gap.setMargins(pad(4), 0, pad(4), 0);
        coming.addView(comingSoon("🎯 每日挑战", "敬请期待"), gap);
        content.addView(coming, matchWrap());

        content.addView(sectionTitle("聊天室"));

        ChatStore chat = ChatStore.get(this);
        LinearLayout chatCard = (LinearLayout) card(content);
        chatCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AudioFx.get(MainActivity.this).sfx(AudioFx.SFX_BUTTON);
                startActivity(new Intent(MainActivity.this, ChatActivity.class).putExtra(ChatActivity.EXTRA_CHANNEL, ChatStore.WORLD));
            }
        });
        LinearLayout chatTop = Ui.row(this);
        chatTop.setGravity(Gravity.CENTER_VERTICAL);
        chatTop.addView(Ui.text(this, "💬 世界频道", theme.text, 14, true),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        int unread = chat.unreadTotal();
        if (unread > 0) chatTop.addView(Ui.badge(this, unread > 99 ? "99+" : String.valueOf(unread), theme.danger));
        chatCard.addView(chatTop, matchWrap());
        String preview;
        if (data.level < 3) {
            preview = "达到 Lv.3 解锁世界频道，快去游戏升级吧";
        } else {
            ChatStore.Message latest = chat.latest(ChatStore.WORLD);
            preview = latest == null ? "暂无消息，来打个招呼吧" : latest.sender + "：" + latest.text;
        }
        TextView previewText = Ui.text(this, preview, theme.subtext, 12, false);
        previewText.setPadding(0, pad(6), 0, 0);
        previewText.setMaxLines(2);
        chatCard.addView(previewText, matchWrap());

        content.addView(sectionTitle("更多功能"));
        LinearLayout quick = Ui.row(this);
        quick.addView(quickButton("🏆 排行榜", new Runnable() {
            @Override
            public void run() {
                startActivity(new Intent(MainActivity.this, LeaderboardActivity.class));
            }
        }), weightParams(0));
        quick.addView(quickButton("🛍 商店", new Runnable() {
            @Override
            public void run() {
                startActivity(new Intent(MainActivity.this, ShopActivity.class));
            }
        }), weightParams(4));
        content.addView(quick, matchWrap());
    }

    private LinearLayout.LayoutParams weightParams(int margin) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        p.setMargins(pad(margin), pad(2), pad(margin), pad(2));
        return p;
    }

    private Button quickButton(String label, final Runnable action) {
        Button b = Ui.button(this, label, theme.grid, theme.text, 13, null);
        b.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AudioFx.get(MainActivity.this).sfx(AudioFx.SFX_BUTTON);
                action.run();
            }
        });
        return b;
    }

    private View comingSoon(String title, String sub) {
        LinearLayout box = Ui.column(this);
        box.setBackground(Ui.round(theme.surface, 14, theme.grid, 1, this));
        box.setPadding(pad(12), pad(10), pad(12), pad(10));
        box.addView(Ui.text(this, title, theme.subtext, 13, true));
        box.addView(Ui.text(this, sub, theme.subtext, 11, false));
        box.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Ui.toast(MainActivity.this, "敬请期待");
            }
        });
        return box;
    }

    private void buildProfileRow() {
        LinearLayout profileRow = Ui.row(this);
        profileRow.setGravity(Gravity.CENTER_VERTICAL);

        AvatarView av = new AvatarView(this);
        av.setAvatar(data.avatar, data.activeFrame(), theme);
        profileRow.addView(av, new LinearLayout.LayoutParams(pad(64), pad(64)));

        LinearLayout nameCol = Ui.column(this);
        nameCol.setPadding(pad(12), 0, 0, 0);
        LinearLayout nameLine = Ui.row(this);
        nameLine.setGravity(Gravity.CENTER_VERTICAL);
        TextView name = Ui.text(this, data.name + "  ✎", theme.text, 18, true);
        nameLine.addView(name);
        nameCol.addView(nameLine);

        TextView lv = Ui.text(this, "Lv." + data.level + " · " + data.getTitle(), theme.subtext, 12, false);
        lv.setPadding(0, pad(3), 0, pad(5));
        nameCol.addView(lv);

        ProgressBar bar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        bar.setMax(Math.max(1, data.expNeeded()));
        bar.setProgress((int) Math.min(data.exp, (long) data.expNeeded()));
        try {
            bar.setProgressTintList(ColorStateList.valueOf(theme.accent));
            bar.setProgressBackgroundTintList(ColorStateList.valueOf(theme.grid));
        } catch (Throwable ignored) {
        }
        nameCol.addView(bar, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, pad(8)));
        TextView expText = Ui.text(this, "EXP " + data.exp + " / " + data.expNeeded(), theme.subtext, 10, false);
        expText.setPadding(0, pad(2), 0, 0);
        nameCol.addView(expText);

        profileRow.addView(nameCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        LinearLayout right = Ui.column(this);
        right.setGravity(Gravity.END);
        TextView coin = Ui.text(this, "🪙 " + data.coins, theme.gold, 13, true);
        TextView gem = Ui.text(this, "💎 " + data.diamonds, theme.accent, 13, true);
        TextView gear = Ui.text(this, "⚙️", theme.text, 20, false);
        gear.setPadding(pad(8), pad(2), 0, pad(2));
        right.addView(coin);
        right.addView(gem);
        right.addView(gear);
        profileRow.addView(right);

        profileRow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AudioFx.get(MainActivity.this).sfx(AudioFx.SFX_BUTTON);
                openProfileSheet();
            }
        });
        content.addView(profileRow, matchWrap());
        content.addView(Ui.spacer(this, 4));
    }

    private LinearLayout bottomBar() {
        LinearLayout bar = Ui.row(this);
        bar.setBackgroundColor(theme.surface);
        bar.setPadding(pad(6), pad(6), pad(6), pad(6));
        int unread = ChatStore.get(this).unreadTotal();
        String chatLabel = "💬 聊天" + (unread > 0 ? " (" + Math.min(unread, 99) + ")" : "");
        addTab(bar, "主页", new Runnable() {
            @Override
            public void run() {
                // 当前页
            }
        }, true);
        addTab(bar, "🏆 排行", new Runnable() {
            @Override
            public void run() {
                startActivity(new Intent(MainActivity.this, LeaderboardActivity.class));
            }
        }, false);
        addTab(bar, "👥 好友", new Runnable() {
            @Override
            public void run() {
                startActivity(new Intent(MainActivity.this, FriendsActivity.class));
            }
        }, false);
        addTab(bar, chatLabel, new Runnable() {
            @Override
            public void run() {
                startActivity(new Intent(MainActivity.this, ChatActivity.class).putExtra(ChatActivity.EXTRA_CHANNEL, ChatStore.WORLD));
            }
        }, false);
        addTab(bar, "🛍 商店", new Runnable() {
            @Override
            public void run() {
                startActivity(new Intent(MainActivity.this, ShopActivity.class));
            }
        }, false);
        return bar;
    }

    private void addTab(LinearLayout bar, String label, final Runnable action, boolean active) {
        TextView t = Ui.text(this, label, active ? theme.accent : theme.subtext, 11.5f, active);
        t.setGravity(Gravity.CENTER);
        t.setPadding(0, pad(8), 0, pad(8));
        t.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AudioFx.get(MainActivity.this).sfx(AudioFx.SFX_BUTTON);
                action.run();
            }
        });
        bar.addView(t, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
    }

    private void openProfileSheet() {
        if (profileDialog != null && profileDialog.isShowing()) return;
        final Dialog dlg = new Dialog(this, R.style.BottomSheetDialog);
        profileDialog = dlg;

        ScrollView sv = new ScrollView(this);
        LinearLayout box = Ui.column(this);
        box.setBackground(Ui.round(theme.surface, 24, this));
        box.setPadding(pad(18), pad(16), pad(18), pad(20));
        sv.addView(box, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout head = Ui.row(this);
        head.setGravity(Gravity.CENTER_VERTICAL);
        AvatarView av = new AvatarView(this);
        av.setAvatar(data.avatar, data.activeFrame(), theme);
        head.addView(av, new LinearLayout.LayoutParams(pad(84), pad(84)));
        LinearLayout info = Ui.column(this);
        info.setPadding(pad(14), 0, 0, 0);
        info.addView(Ui.text(this, data.name, theme.text, 20, true));
        TextView meta = Ui.text(this, "Lv." + data.level + " · " + data.getTitle(), theme.subtext, 12.5f, false);
        meta.setPadding(0, pad(4), 0, pad(4));
        info.addView(meta);
        int rank = (int) Math.max(1, 1000 - data.highScore / 20);
        info.addView(Ui.text(this, "全球排名 #" + rank + " · 历史最高 " + data.highScore, theme.subtext, 11.5f, false));
        int expNow = (int) data.exp;
        int expNeed = data.expNeeded();
        info.addView(Ui.text(this, "EXP " + expNow + " / " + expNeed, theme.accent, 11.5f, true));
        Button avatarBtn = Ui.button(this, "更换头像", theme.grid, theme.text, 11.5f, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dlg.dismiss();
                chooseAvatar();
            }
        });
        LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, pad(34));
        alp.topMargin = pad(4);
        info.addView(avatarBtn, alp);
        head.addView(info, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        box.addView(head, matchWrap());

        LinearLayout balance = Ui.row(this);
        balance.setPadding(0, pad(12), 0, pad(10));
        balance.addView(Ui.text(this, "🪙 金币  " + data.coins, theme.gold, 14, true), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        balance.addView(Ui.text(this, "💎 钻石  " + data.diamonds, theme.accent, 14, true), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        Button rename = Ui.button(this, "修改昵称", theme.grid, theme.text, 11.5f, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dlg.dismiss();
                editName();
            }
        });
        balance.addView(rename, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, pad(36)));
        box.addView(balance, matchWrap());

        String[][] items = {
                {"⚙️ 设置", "设置"}, {"🏆 排行榜", "排行榜"}, {"🛍️ 商店", "商店"},
                {"📊 统计", "统计"}, {"👥 好友", "好友"}, {"🎁 礼包", "礼包"},
                {"🏅 成就", "成就"}, {"💾 存档", "存档"}, {"❓ 帮助", "帮助"}
        };
        for (int rowIdx = 0; rowIdx < 3; rowIdx++) {
            LinearLayout row = Ui.row(this);
            for (int colIdx = 0; colIdx < 3; colIdx++) {
                int idx = rowIdx * 3 + colIdx;
                final String kind = items[idx][1];
                String label = items[idx][0];
                if ("礼包".equals(kind) && !PlayerData.today().equals(data.lastLoginDate)) label += " 🔴";
                if ("成就".equals(kind) && claimableAchievements > 0) label += " 🔴";
                if ("好友".equals(kind) && ChatStore.get(this).unread(ChatStore.FRIEND) > 0) label += " 🔴";
                Button b = Ui.button(this, label, theme.grid, theme.text, 13, new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        AudioFx.get(MainActivity.this).sfx(AudioFx.SFX_BUTTON);
                        dlg.dismiss();
                        openDrawerItem(kind);
                    }
                });
                LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, pad(54), 1f);
                p.setMargins(pad(4), pad(4), pad(4), pad(4));
                row.addView(b, p);
            }
            box.addView(row, matchWrap());
        }

        dlg.setContentView(sv);
        dlg.show();
        Window w = dlg.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, (int) (getResources().getDisplayMetrics().heightPixels * 0.82));
            w.setGravity(Gravity.BOTTOM);
        }
    }

    private void chooseAvatar() {
        final String[] free = {"🐱", "🐶", "🐼", "🦊", "🐸", "🐧", "🐨", "🦁", "🐯", "🐰", "🐵", "🐷"};
        final List<String> options = new ArrayList<>();
        for (String s : free) options.add(s);
        for (Shop.Product p : Shop.AVATARS) {
            if (data.ownedAvatars.contains(p.id)) {
                String emoji = Shop.avatarEmoji(p.id);
                if (!options.contains(emoji)) options.add(emoji);
            }
        }
        LinearLayout box = Ui.column(this);
        box.setPadding(pad(14), pad(6), pad(14), pad(6));
        LinearLayout row = Ui.row(this);
        row.setGravity(Gravity.CENTER);
        box.addView(row, matchWrap());
        for (int i = 0; i < options.size(); i++) {
            if (i > 0 && i % 5 == 0) {
                row = Ui.row(this);
                row.setGravity(Gravity.CENTER);
                box.addView(row, matchWrap());
            }
            final String emoji = options.get(i);
            TextView tv = Ui.text(this, emoji, theme.text, 28, false);
            tv.setGravity(Gravity.CENTER);
            tv.setBackground(Ui.round(emoji.equals(data.avatar) ? theme.accent : theme.grid, 14, this));
            tv.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    data.avatar = emoji;
                    data.save();
                    if (avatarDialog != null) avatarDialog.dismiss();
                    Ui.toast(MainActivity.this, "头像已更换");
                    buildUi();
                }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, pad(52), 1f);
            lp.setMargins(pad(3), pad(3), pad(3), pad(3));
            row.addView(tv, lp);
        }
        TextView note = Ui.text(this, "更多特殊头像可在商店购买后使用", theme.subtext, 11.5f, false);
        note.setPadding(0, pad(8), 0, 0);
        box.addView(note, matchWrap());
        avatarDialog = new AlertDialog.Builder(this, android.R.style.Theme_Material_Light_Dialog_Alert)
                .setTitle("选择头像")
                .setView(box)
                .setNegativeButton("取消", null)
                .show();
    }

    private void openDrawerItem(String kind) {
        switch (kind) {
            case "设置":
                startActivity(new Intent(this, SettingsActivity.class));
                break;
            case "排行榜":
                startActivity(new Intent(this, LeaderboardActivity.class));
                break;
            case "商店":
                startActivity(new Intent(this, ShopActivity.class));
                break;
            case "统计":
                startActivity(new Intent(this, StatsActivity.class));
                break;
            case "好友":
                startActivity(new Intent(this, FriendsActivity.class));
                break;
            case "礼包":
                startActivity(new Intent(this, RewardActivity.class));
                break;
            case "成就":
                startActivity(new Intent(this, AchievementsActivity.class));
                break;
            case "存档":
                Backup.showArchiveDialog(this, data, theme);
                break;
            case "帮助":
                showHelp();
                break;
            default:
                break;
        }
    }

    private void editName() {
        Ui.prompt(this, "修改昵称", "2-12位中文/英文/数字", data.name, false, new Ui.InputCallback() {
            @Override
            public void onInput(String value) {
                applyName(value);
            }
        });
    }

    private void applyName(String raw) {
        String name = ChatStore.sanitize(raw == null ? "" : raw.trim());
        if (!name.matches("[\\u4e00-\\u9fa5A-Za-z0-9]{2,12}")) {
            Ui.alert(this, "昵称不可用", "昵称需为 2-12 位中文、英文或数字（特殊字符会被过滤）。");
            return;
        }
        if (name.equals(data.name)) {
            Ui.toast(this, "昵称未变化");
            return;
        }
        String[] taken = {"方块玩家", "小方块", "旋转大师", "方块小王子", "T-spin爱好者"};
        for (String t : taken) {
            if (t.equals(name)) {
                Ui.alert(this, "昵称不可用", "该昵称已被占用，请换一个。");
                return;
            }
        }
        if (data.nameChanges > 0) {
            long elapsed = System.currentTimeMillis() - data.lastNameChange;
            long cd = 7L * 24 * 3600 * 1000;
            if (elapsed < cd) {
                long days = (cd - elapsed + 86400000L - 1) / 86400000L;
                Ui.alert(this, "改名冷却中", "每 7 天可修改一次昵称，还需等待约 " + days + " 天。");
                return;
            }
            if (!data.spendCoins(100)) {
                Ui.alert(this, "金币不足", "再次修改昵称需要消耗 100 金币。");
                return;
            }
        }
        data.name = name;
        data.nameChanges++;
        data.lastNameChange = System.currentTimeMillis();
        data.save();
        Ui.toast(this, "昵称已修改为 " + name);
        buildUi();
    }

    private void showHelp() {
        String msg = "【经典模式】\n10×20 棋盘，7 种方块 7-bag 随机，SRS 旋转与踢墙。\n"
                + "单/双/三/四行消除：100/300/500/800 × 等级；连击额外 +50 × 连击 × 等级。\n"
                + "只有消除行才会获得分数与金币；软降/硬降不再加分。每消除 10 行升 1 级，等级越高下落越快。\n\n"
                + "【对战模式】\n与电脑对手实时对战，消除 2~4 行可向对手投掷干扰行；干扰行出现后 1.5 秒落下，期间消除行可抵消。\n"
                + "先达到 5000 分且分数更高者获胜，或对手顶出即获胜；限时 3 分钟。\n\n"
                + "【操作】\n◀ ▶ 左右移动，⬇ 软降，↻ 旋转，⤓ 立即硬降；也可在棋盘上滑动操作。\n"
                + "键盘：方向键移动/软降，↑ 旋转，空格 硬降。\n\n"
                + "【道具】\n减速器、清行炸弹、冻结器、双倍积分卡、护盾、干扰加倍器、时间延长器，\n"
                + "每局有使用次数上限，可在游戏下方道具栏使用。\n\n"
                + "【离线说明】\n本版本为离线单机体验版：聊天、排行榜、充值等为本地模拟，数据保存在本机。\n"
                + "可通过 设置 → 存档管理 导出/导入存档。";
        Ui.alert(this, "帮助", msg);
    }
}
