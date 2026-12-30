package com.luojiejiang.tetris;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** 好友：添加/删除好友、显示在线状态、发起挑战与私聊。 */
public class FriendsActivity extends BaseActivity {
    private static final String[] SUGGESTIONS = {
            "小方块", "旋转大师", "方块小王子", "T-spin爱好者", "极速玩家",
            "夜行者", "像素旅人", "云端高手", "星河漫游", "幸运方块",
            "消除大师", "连击狂人", "星星点灯", "极简主义", "无尽挑战"
    };

    private LinearLayout body;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        initScrollPage();
        content.addView(topBar("好友"), matchWrap());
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
        LinearLayout head = (LinearLayout) card(body);
        LinearLayout top = Ui.row(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.addView(Ui.text(this, "👥 我的好友（" + data.friends.size() + "）", theme.text, 15, true),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        head.addView(top, matchWrap());
        TextView hint = Ui.text(this, "可以添加好友、查看在线状态、直接发起对战或私聊。添加 10 个好友可达成「社交达人」成就。离线版好友与在线状态为本地模拟。",
                theme.subtext, 12, false);
        hint.setLineSpacing(pad(3), 1f);
        hint.setPadding(0, pad(6), 0, pad(9));
        head.addView(hint, matchWrap());
        android.widget.Button add = Ui.button(this, "＋ 输入名称添加好友", theme.button, theme.buttonText, 13, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Ui.prompt(FriendsActivity.this, "添加好友", "输入好友名称（1-12 个字符）", "", false, new Ui.InputCallback() {
                    @Override
                    public void onInput(String value) {
                        addFriend(value);
                    }
                });
            }
        });
        head.addView(add, matchWrap());

        if (data.friends.isEmpty()) {
            TextView empty = Ui.text(this, "还没有好友，从下方推荐列表添加吧。", theme.subtext, 12.5f, false);
            empty.setPadding(pad(2), pad(12), pad(2), pad(4));
            body.addView(empty, matchWrap());
        } else {
            body.addView(sectionTitle("好友列表"), matchWrap());
            for (final String name : new ArrayList<>(data.friends)) {
                addFriendCard(name);
            }
        }

        body.addView(sectionTitle("推荐好友"), matchWrap());
        List<String> toShow = new ArrayList<>();
        for (String s : SUGGESTIONS) {
            if (!data.friends.contains(s) && !s.equals(data.name)) toShow.add(s);
        }
        if (toShow.isEmpty()) {
            TextView all = Ui.text(this, "推荐列表中的玩家都已经是你的好友了！", theme.subtext, 12.5f, false);
            all.setPadding(pad(2), pad(4), pad(2), pad(4));
            body.addView(all, matchWrap());
        } else {
            for (final String name : toShow) addSuggestion(name);
        }
        body.addView(Ui.spacer(this, 12), matchWrap());
    }

    private void addFriend(String raw) {
        if (raw == null) return;
        String name = raw.trim();
        if (name.isEmpty()) {
            Ui.toast(this, "请输入好友名称");
            return;
        }
        if (name.length() > 12) {
            Ui.toast(this, "好友名称最多 12 个字符");
            return;
        }
        if (name.equals(data.name)) {
            Ui.toast(this, "不能添加自己为好友");
            return;
        }
        if (data.friends.contains(name)) {
            Ui.toast(this, "对方已经是你的好友");
            return;
        }
        data.friends.add(name);
        data.save();
        AudioFx.get(this).sfx(AudioFx.SFX_BUTTON);
        Ui.toast(this, "已添加好友：" + name + "（离线模拟）");
        rebuild();
    }

    private void removeFriend(final String name) {
        Ui.confirm(this, "删除好友", "确定将「" + name + "」从好友列表中删除吗？", new android.content.DialogInterface.OnClickListener() {
            @Override
            public void onClick(android.content.DialogInterface dialog, int which) {
                data.friends.remove(name);
                data.save();
                Ui.toast(FriendsActivity.this, "已删除好友：" + name);
                rebuild();
            }
        });
    }

    private boolean online(String name) {
        return (Math.abs(name.hashCode()) % 3) != 0;
    }

    private void addFriendCard(final String name) {
        LinearLayout c = (LinearLayout) card(body);
        LinearLayout top = Ui.row(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        int h = Math.abs(name.hashCode());
        AvatarView av = new AvatarView(this);
        av.setAvatar(new String[]{"🐱", "🐶", "🐼", "🦊", "🐸", "🐧", "🐨", "🦁", "🐯", "🐰"}[h % 10],
                new String[]{"frame_default", "frame_bronze", "frame_silver", "frame_gold"}[h % 4], theme);
        LinearLayout.LayoutParams ap = new LinearLayout.LayoutParams(pad(44), pad(44));
        ap.setMargins(0, 0, pad(10), 0);
        top.addView(av, ap);
        LinearLayout info = Ui.column(this);
        info.addView(Ui.text(this, name, theme.text, 14.5f, true));
        boolean on = online(name);
        TextView st = Ui.text(this, (on ? "● 在线" : "○ 离线（可发送挑战邀请）"), on ? 0xFF66BB6A : theme.subtext, 11.5f, false);
        st.setPadding(0, pad(3), 0, 0);
        info.addView(st);
        top.addView(info, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        c.addView(top, matchWrap());

        LinearLayout actions = Ui.row(this);
        actions.setPadding(0, pad(9), 0, 0);
        android.widget.Button challenge = Ui.button(this, "挑战", theme.button, theme.buttonText, 12.5f, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent it = new Intent(FriendsActivity.this, GameActivity.class);
                it.putExtra(GameActivity.EXTRA_MODE, "battle");
                it.putExtra(GameActivity.EXTRA_OPPONENT, name);
                startActivity(it);
            }
        });
        android.widget.Button chat = Ui.button(this, "私聊", theme.grid, theme.text, 12.5f, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(FriendsActivity.this, ChatActivity.class)
                        .putExtra("channel", ChatStore.PRIVATE));
            }
        });
        android.widget.Button del = Ui.button(this, "删除", 0xFF8A2A2A, 0xFFFFFFFF, 12.5f, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                removeFriend(name);
            }
        });
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        bp.setMargins(pad(3), 0, pad(3), 0);
        actions.addView(challenge, bp);
        actions.addView(chat, bp);
        actions.addView(del, bp);
        c.addView(actions, matchWrap());
    }

    private void addSuggestion(final String name) {
        LinearLayout c = (LinearLayout) card(body);
        LinearLayout row = Ui.row(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.addView(Ui.text(this, name, theme.text, 13.5f, false),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        android.widget.Button add = Ui.button(this, "添加", theme.grid, theme.text, 12.5f, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                addFriend(name);
            }
        });
        add.setPadding(pad(14), pad(5), pad(14), pad(5));
        row.addView(add);
        c.addView(row, matchWrap());
    }
}
