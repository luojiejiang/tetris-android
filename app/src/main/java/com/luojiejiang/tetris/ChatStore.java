package com.luojiejiang.tetris;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

/** 聊天数据本地模拟存储（世界/好友/私聊/系统）。 */
public class ChatStore {
    public static final String WORLD = "world";
    public static final String FRIEND = "friend";
    public static final String PRIVATE = "private";
    public static final String SYSTEM = "system";

    public static class Message {
        public String channel;
        public String sender;
        public String text;
        public long time;
        public int type; // 0 普通, 1 系统, 2 成就播报, 3 好友频道, 4 私聊
    }

    private static ChatStore instance;
    private final SharedPreferences prefs;
    private final Map<String, List<Message>> channels = new LinkedHashMap<>();
    private final Map<String, Integer> unread = new HashMap<>();
    private final Random random = new Random();
    private String openChannel = "";
    private long lastWorldSend = 0;
    private long lastFriendSend = 0;

    private ChatStore(Context c) {
        prefs = c.getApplicationContext().getSharedPreferences("tetris_chat", Context.MODE_PRIVATE);
        channels.put(WORLD, new ArrayList<Message>());
        channels.put(FRIEND, new ArrayList<Message>());
        channels.put(PRIVATE, new ArrayList<Message>());
        channels.put(SYSTEM, new ArrayList<Message>());
        load();
    }

    public static synchronized ChatStore get(Context c) {
        if (instance == null) instance = new ChatStore(c);
        return instance;
    }

    private void load() {
        String state = prefs.getString("state", null);
        if (state == null) {
            seed();
            save();
            return;
        }
        try {
            JSONObject o = new JSONObject(state);
            for (String ch : channels.keySet()) {
                JSONArray arr = o.optJSONArray("msgs_" + ch);
                if (arr != null) {
                    List<Message> list = channels.get(ch);
                    for (int i = 0; i < arr.length(); i++) {
                        JSONObject m = arr.optJSONObject(i);
                        if (m == null) continue;
                        Message msg = new Message();
                        msg.channel = m.optString("c", ch);
                        msg.sender = m.optString("s", "");
                        msg.text = m.optString("t", "");
                        msg.time = m.optLong("tm", 0);
                        msg.type = m.optInt("ty", 0);
                        list.add(msg);
                    }
                }
                unread.put(ch, o.optInt("unread_" + ch, 0));
            }
        } catch (Exception e) {
            seed();
        }
    }

    private void seed() {
        long now = System.currentTimeMillis();
        addInternal(WORLD, "方块小王子", "有没有人一起冲分？", now - 5 * 60000, 0, true);
        addInternal(WORLD, "旋转达人", "刚打出四行消除，太爽了！", now - 3 * 60000, 0, true);
        addInternal(WORLD, "T-spin爱好者", "今晚目标 5000 分，谁来应战？", now - 60000, 0, true);
        addInternal(FRIEND, "小方块", "来一局对战吗？", now - 8 * 60000, 3, true);
        addInternal(FRIEND, "旋转大师", "今晚 8 点组队上分～", now - 2 * 60000, 3, true);
        addInternal(SYSTEM, "公告", "欢迎来到俄罗斯方块！完成每日任务可领取金币与钻石。", now - 30 * 60000, 1, true);
        addInternal(SYSTEM, "活动", "七日登录奖励已上线，连续登录第 7 天可领取时间延长器与钻石。", now - 10 * 60000, 1, true);
        unread.put(WORLD, 1);
        unread.put(FRIEND, 0);
        unread.put(PRIVATE, 0);
        unread.put(SYSTEM, 1);
    }

    private void addInternal(String channel, String sender, String text, long time, int type, boolean silent) {
        Message m = new Message();
        m.channel = channel;
        m.sender = sender;
        m.text = text;
        m.time = time;
        m.type = type;
        List<Message> list = channels.get(channel);
        if (list == null) return;
        list.add(m);
        int limit = PRIVATE.equals(channel) ? 50 : 100;
        while (list.size() > limit) list.remove(0);
        if (!silent && !channel.equals(openChannel)) {
            Integer u = unread.get(channel);
            unread.put(channel, (u == null ? 0 : u) + 1);
        }
        if (!silent) save();
    }

    public void addMessage(String channel, String sender, String text, int type) {
        addInternal(channel, sender, text, System.currentTimeMillis(), type, false);
    }

    public void addSystemMessage(String sender, String text) {
        addInternal(SYSTEM, sender, text, System.currentTimeMillis(), 1, false);
    }

    public void addAchievementBroadcast(String playerName, String achievementName) {
        addInternal(WORLD, "成就播报", "🎉 恭喜 " + playerName + " 达成成就「" + achievementName + "」！", System.currentTimeMillis(), 2, false);
    }

    public List<Message> messages(String channel) {
        List<Message> list = channels.get(channel);
        return list == null ? new ArrayList<Message>() : list;
    }

    public List<Message> recent(String channel, int count) {
        List<Message> list = messages(channel);
        int from = Math.max(0, list.size() - count);
        return new ArrayList<>(list.subList(from, list.size()));
    }

    public Message latest(String channel) {
        List<Message> list = messages(channel);
        return list.isEmpty() ? null : list.get(list.size() - 1);
    }

    public int unread(String channel) {
        Integer u = unread.get(channel);
        return u == null ? 0 : u;
    }

    public int unreadTotal() {
        int n = 0;
        for (Integer u : unread.values()) n += u == null ? 0 : u;
        return n;
    }

    public void open(String channel) {
        openChannel = channel == null ? "" : channel;
        if (!openChannel.isEmpty()) {
            unread.put(openChannel, 0);
            save();
        }
    }

    public void close() {
        openChannel = "";
    }

    public long worldCooldownRemaining() {
        return Math.max(0, 5000 - (System.currentTimeMillis() - lastWorldSend));
    }

    public long friendCooldownRemaining() {
        return Math.max(0, 3000 - (System.currentTimeMillis() - lastFriendSend));
    }

    /** 发送消息，返回错误文本；成功返回 null。 */
    public String send(String channel, String rawText, String sender, PlayerData d) {
        String text = sanitize(rawText);
        if (text.isEmpty()) return "请输入内容";
        if (text.length() > 200) return "消息过长（最多200字）";
        if (WORLD.equals(channel)) {
            if (d.level < 3) return "等级达到 Lv.3 后才能在世界频道发言";
            long cd = worldCooldownRemaining();
            if (cd > 0) return "发言过于频繁，请 " + ((cd + 999) / 1000) + " 秒后再试";
            lastWorldSend = System.currentTimeMillis();
            addInternal(WORLD, sender, text, lastWorldSend, 0, false);
        } else if (FRIEND.equals(channel)) {
            long cd = friendCooldownRemaining();
            if (cd > 0) return "好友频道发言过于频繁，请 " + ((cd + 999) / 1000) + " 秒后再试";
            lastFriendSend = System.currentTimeMillis();
            addInternal(FRIEND, sender, text, lastFriendSend, 3, false);
        } else if (PRIVATE.equals(channel)) {
            addInternal(PRIVATE, sender, text, System.currentTimeMillis(), 4, false);
        } else {
            return "系统频道不可发言";
        }
        return null;
    }

    public void fakeReply(String channel, String friendName) {
        String[] replies = {"好呀，来一局！", "这个操作可以啊", "哈哈哈，继续冲分", "我刚刚也打出一个 Tetris", "晚上一起上分", "收到～"};
        String[] names = {"小方块", "旋转大师", "方块小王子", "T-spin爱好者"};
        String text = replies[random.nextInt(replies.length)];
        if (PRIVATE.equals(channel)) {
            addInternal(PRIVATE, friendName, text, System.currentTimeMillis(), 4, false);
        } else if (FRIEND.equals(channel)) {
            addInternal(FRIEND, friendName, text, System.currentTimeMillis(), 3, false);
        } else if (WORLD.equals(channel)) {
            addInternal(WORLD, names[random.nextInt(names.length)], text, System.currentTimeMillis(), 0, false);
        }
    }

    public static String sanitize(String text) {
        if (text == null) return "";
        String s = text.trim();
        String[] bad = {"fuck", "shit", "傻逼", "操你", "妈的", "垃圾", "bitch", "damn"};
        for (String b : bad) {
            s = s.replaceAll("(?i)" + java.util.regex.Pattern.quote(b), "***");
        }
        return s;
    }

    public static String formatTime(long time) {
        if (time <= 0) return "";
        return new SimpleDateFormat("HH:mm", Locale.US).format(new Date(time));
    }

    /** 清除并重新分配全部本地聊天数据（恢复初始种子）。 */
    public void resetAll() {
        channels.clear();
        channels.put(WORLD, new ArrayList<Message>());
        channels.put(FRIEND, new ArrayList<Message>());
        channels.put(PRIVATE, new ArrayList<Message>());
        channels.put(SYSTEM, new ArrayList<Message>());
        unread.clear();
        openChannel = "";
        lastWorldSend = 0;
        lastFriendSend = 0;
        seed();
        save();
    }

    private void save() {
        JSONObject o = new JSONObject();
        try {
            for (String ch : channels.keySet()) {
                JSONArray arr = new JSONArray();
                for (Message m : channels.get(ch)) {
                    JSONObject jo = new JSONObject();
                    jo.put("c", m.channel);
                    jo.put("s", m.sender);
                    jo.put("t", m.text);
                    jo.put("tm", m.time);
                    jo.put("ty", m.type);
                    arr.put(jo);
                }
                o.put("msgs_" + ch, arr);
                Integer u = unread.get(ch);
                o.put("unread_" + ch, u == null ? 0 : u);
            }
        } catch (JSONException ignored) {
        }
        prefs.edit().putString("state", o.toString()).apply();
    }
}
