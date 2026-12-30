package com.luojiejiang.tetris;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.InputFilter;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.List;

/** 聊天界面：世界 / 好友 / 私聊 / 系统四个频道。 */
public class ChatActivity extends BaseActivity {
    public static final String EXTRA_CHANNEL = "channel";
    private String channel = ChatStore.WORLD;
    private String privateTarget = "小方块";
    private final String[] demoFriends = {"小方块", "旋转大师", "方块小王子", "T-spin爱好者"};

    private LinearLayout tabRow;
    private ScrollView scroll;
    private LinearLayout messageBox;
    private LinearLayout inputRow;
    private EditText input;
    private android.widget.Button sendButton;
    private LinearLayout targetRow;
    private TextView targetText;
    private TextView cooldownLabel;
    private Handler handler;
    private boolean refreshing;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        String start = getIntent().getStringExtra(EXTRA_CHANNEL);
        if (start != null && (ChatStore.WORLD.equals(start) || ChatStore.FRIEND.equals(start)
                || ChatStore.PRIVATE.equals(start) || ChatStore.SYSTEM.equals(start))) {
            channel = start;
        }
        handler = new Handler(Looper.getMainLooper());
        initFixedPage();

        content.addView(topBar("聊天"), matchWrap());

        tabRow = Ui.row(this);
        tabRow.setPadding(pad(10), 0, pad(10), pad(6));
        content.addView(tabRow, matchWrap());

        TextView notice = Ui.text(this, "", theme.subtext, 12, false);
        notice.setVisibility(View.GONE);

        scroll = new ScrollView(this);
        scroll.setBackgroundColor(theme.bg);
        scroll.setFillViewport(true);
        scroll.setClipToPadding(false);
        scroll.setPadding(pad(6), pad(4), pad(6), pad(4));
        messageBox = new LinearLayout(this);
        messageBox.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(messageBox, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        content.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        cooldownLabel = Ui.text(this, "", theme.subtext, 11.5f, false);
        cooldownLabel.setPadding(pad(14), pad(4), pad(14), pad(2));
        content.addView(cooldownLabel, matchWrap());

        targetRow = Ui.row(this);
        targetRow.setGravity(Gravity.CENTER_VERTICAL);
        targetRow.setPadding(pad(12), pad(4), pad(12), pad(4));
        targetRow.setBackgroundColor(theme.surface);
        targetText = Ui.text(this, "", theme.accent2, 12.5f, true);
        targetRow.addView(targetText, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        targetRow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cyclePrivateTarget();
            }
        });
        targetRow.setVisibility(View.GONE);
        content.addView(targetRow, matchWrap());

        inputRow = Ui.row(this);
        inputRow.setGravity(Gravity.CENTER_VERTICAL);
        inputRow.setPadding(pad(10), pad(6), pad(10), pad(10));
        inputRow.setBackgroundColor(theme.bg);
        input = new EditText(this);
        input.setHintTextColor(theme.subtext);
        input.setTextColor(theme.text);
        input.setSingleLine(true);
        input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(200)});
        input.setTextSize(14f * Ui.textScale);
        input.setBackground(Ui.round(theme.surface, 20, theme.grid, 1, this));
        input.setPadding(pad(14), pad(9), pad(14), pad(9));
        inputRow.addView(input, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        sendButton = Ui.button(this, "发送", theme.accent, 0xFFFFFFFF, 13.5f, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                send();
            }
        });
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sp.setMargins(pad(8), 0, 0, 0);
        inputRow.addView(sendButton, sp);
        content.addView(inputRow, matchWrap());

        switchChannel(channel);
        startCooldownTicker();
    }

    private void buildTabs() {
        tabRow.removeAllViews();
        ChatStore store = ChatStore.get(this);
        String[] ids = {ChatStore.WORLD, ChatStore.FRIEND, ChatStore.PRIVATE, ChatStore.SYSTEM};
        String[] labels = {"世界", "好友", "私聊", "系统"};
        for (int i = 0; i < ids.length; i++) {
            final String id = ids[i];
            int unread = store.unread(id);
            String label = labels[i] + (unread > 0 ? " (" + unread + ")" : "");
            boolean selected = id.equals(channel);
            final android.widget.Button b = Ui.button(this, label,
                    selected ? theme.accent : theme.grid,
                    selected ? 0xFFFFFFFF : theme.text, 13f, null);
            b.setBackground(selected
                    ? Ui.gradient(Ui.lighten(theme.accent, 0.12f), theme.accent, 14, this)
                    : Ui.gradient(Ui.lighten(theme.grid, 0.06f), theme.grid, 14, this));
            b.setPadding(pad(4), pad(8), pad(4), pad(8));
            b.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    AudioFx.get(ChatActivity.this).sfx(AudioFx.SFX_BUTTON);
                    switchChannel(id);
                }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            lp.setMargins(pad(3), 0, pad(3), 0);
            tabRow.addView(b, lp);
        }
    }

    private void switchChannel(String id) {
        channel = id;
        ChatStore.get(this).open(channel);
        inputRow.setVisibility(ChatStore.SYSTEM.equals(channel) ? View.GONE : View.VISIBLE);
        targetRow.setVisibility(ChatStore.PRIVATE.equals(channel) ? View.VISIBLE : View.GONE);
        updateTargetLabel();
        updateCooldownLabel();
        refresh();
    }

    private void updateTargetLabel() {
        targetText.setText("私聊对象：" + privateTarget + "（点击切换）");
        if (ChatStore.PRIVATE.equals(channel)) {
            input.setHint("私聊 " + privateTarget + "（保留最近50条）");
        } else if (ChatStore.FRIEND.equals(channel)) {
            input.setHint("发到好友频道（3秒冷却）");
        } else {
            input.setHint("世界频道（Lv.3 可发言，5秒冷却）");
        }
    }

    private void cyclePrivateTarget() {
        int idx = 0;
        for (int i = 0; i < demoFriends.length; i++) {
            if (demoFriends[i].equals(privateTarget)) {
                idx = i;
                break;
            }
        }
        privateTarget = demoFriends[(idx + 1) % demoFriends.length];
        AudioFx.get(this).sfx(AudioFx.SFX_BUTTON);
        updateTargetLabel();
    }

    private void refresh() {
        refreshing = true;
        buildTabs();
        messageBox.removeAllViews();
        List<ChatStore.Message> list = ChatStore.get(this).messages(channel);
        for (ChatStore.Message m : list) {
            messageBox.addView(buildMessage(m), matchWrap());
        }
        refreshing = false;
        scroll.post(new Runnable() {
            @Override
            public void run() {
                scroll.fullScroll(View.FOCUS_DOWN);
            }
        });
    }

    private View buildMessage(final ChatStore.Message m) {
        boolean system = ChatStore.SYSTEM.equals(channel) || m.type == 1;
        if (system) {
            LinearLayout wrap = new LinearLayout(this);
            wrap.setOrientation(LinearLayout.VERTICAL);
            wrap.setGravity(Gravity.CENTER);
            wrap.setPadding(pad(20), pad(5), pad(20), pad(5));
            TextView time = Ui.text(this, ChatStore.formatTime(m.time) + "  " + m.sender, theme.gold, 11.5f, true);
            time.setGravity(Gravity.CENTER);
            wrap.addView(time, matchWrap());
            TextView text = Ui.text(this, m.text, theme.gold, 13f, false);
            text.setGravity(Gravity.CENTER);
            text.setLineSpacing(pad(3), 1f);
            text.setPadding(0, pad(4), 0, 0);
            wrap.addView(text, matchWrap());
            return wrap;
        }

        boolean own = data.name != null && data.name.equals(m.sender);
        int border;
        int senderColor;
        int textColor = theme.text;
        if (m.type == 2) {
            border = theme.combo;
            senderColor = theme.combo;
        } else if (m.type == 3) {
            border = 0xFF4CAF50;
            senderColor = 0xFF66BB6A;
        } else if (m.type == 4) {
            border = 0xFF9B6BFF;
            senderColor = 0xFFB388FF;
        } else {
            border = own ? theme.accent : theme.grid;
            senderColor = own ? theme.accent : theme.accent2;
        }

        LinearLayout row = Ui.row(this);
        row.setPadding(0, pad(4), 0, pad(4));
        row.setGravity(own ? Gravity.RIGHT : Gravity.LEFT);

        LinearLayout bubble = new LinearLayout(this);
        bubble.setOrientation(LinearLayout.VERTICAL);
        bubble.setBackground(Ui.round(theme.surface, 14, border, 1, this));
        bubble.setPadding(pad(12), pad(8), pad(12), pad(9));

        TextView head = Ui.text(this, (m.type == 2 ? "🏆 " : "") + m.sender + "   " + ChatStore.formatTime(m.time),
                senderColor, 11.5f, true);
        bubble.addView(head, wrapWrap());
        TextView body = Ui.text(this, m.text, textColor, 13.5f, false);
        body.setLineSpacing(pad(3), 1f);
        body.setPadding(0, pad(4), 0, 0);
        body.setMaxWidth((int) (Ui.dp(this, 240)));
        bubble.addView(body, wrapWrap());

        bubble.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                Ui.confirm(ChatActivity.this, "举报消息", "确定向管理员举报该消息吗？", new android.content.DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(android.content.DialogInterface dialog, int which) {
                        Ui.toast(ChatActivity.this, "已提交举报（模拟）");
                    }
                });
                return true;
            }
        });

        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        if (own) {
            View spacer = new View(this);
            row.addView(spacer, new LinearLayout.LayoutParams(0, 1, 1f));
            row.addView(bubble, bp);
        } else {
            row.addView(bubble, bp);
            View spacer = new View(this);
            row.addView(spacer, new LinearLayout.LayoutParams(0, 1, 1f));
        }
        return row;
    }

    private void send() {
        String text = input.getText().toString().trim();
        String error = ChatStore.get(this).send(channel, text, data.name, data);
        if (error != null) {
            Ui.toast(this, error);
            return;
        }
        input.setText("");
        AudioFx.get(this).sfx(AudioFx.SFX_BUTTON);
        refresh();
        final String ch = channel;
        final String target = privateTarget;
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (isFinishing() || isDestroyed()) return;
                ChatStore.get(ChatActivity.this).fakeReply(ch, target);
                if (ch.equals(channel)) refresh();
                else buildTabs();
            }
        }, 1200);
    }

    private void updateCooldownLabel() {
        ChatStore store = ChatStore.get(this);
        if (ChatStore.SYSTEM.equals(channel)) {
            cooldownLabel.setText("系统频道仅可查看公告，不能发言。");
            return;
        }
        if (ChatStore.WORLD.equals(channel)) {
            if (data.level < 3) {
                cooldownLabel.setText("世界频道发言需要 Lv.3，当前 Lv." + data.level + "。");
                return;
            }
            long cd = store.worldCooldownRemaining();
            cooldownLabel.setText(cd > 0 ? "世界频道冷却中：" + ((cd + 999) / 1000) + " 秒" : "世界频道已就绪（5秒冷却，保留最近100条）");
        } else if (ChatStore.FRIEND.equals(channel)) {
            long cd = store.friendCooldownRemaining();
            cooldownLabel.setText(cd > 0 ? "好友频道冷却中：" + ((cd + 999) / 1000) + " 秒" : "好友频道已就绪（3秒冷却）");
        } else {
            cooldownLabel.setText("私聊消息保存在本机（最近50条）；对方回复为离线模拟。");
        }
    }

    private void startCooldownTicker() {
        handler.post(new Runnable() {
            @Override
            public void run() {
                if (isFinishing() || isDestroyed()) return;
                updateCooldownLabel();
                handler.postDelayed(this, 500);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        ChatStore.get(this).open(channel);
        if (!refreshing) refresh();
    }

    @Override
    protected void onPause() {
        super.onPause();
        ChatStore.get(this).close();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (handler != null) handler.removeCallbacksAndMessages(null);
    }
}
