package com.luojiejiang.tetris;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * 本地玩家数据与设置。全部持久化为一个 JSON 字符串，便于导出/导入存档。
 */
public class PlayerData {
    public static final String PREFS = "tetris_player";
    public static final String[] SKIN_IDS = {"skin_classic", "skin_neon", "skin_candy", "skin_gold", "skin_dark", "skin_pixel", "skin_rainbow", "skin_crystal"};
    public static final String[] FRAME_IDS = {"frame_default", "frame_bronze", "frame_silver", "frame_gold", "frame_diamond", "frame_fire", "frame_starry"};
    public static final String[] THEME_IDS = {"theme_dark", "theme_star", "theme_forest", "theme_sakura", "theme_cyber", "theme_ocean"};
    public static final String[] ITEM_IDS = {"slow", "bomb", "freeze", "double", "shield", "attack2", "time"};

    private final SharedPreferences prefs;

    // 玩家信息
    public String name = "方块玩家";
    public String avatar = "🐱";
    public String frame = "frame_default";
    public String skin = "skin_classic";
    public String theme = "theme_dark";
    public String titleOverride = "";

    // 等级与货币
    public int level = 1;
    public long exp = 0;
    public long coins = 800;
    public long diamonds = 30;
    public long highScore = 0;
    public long bestBattleScore = 0;
    public long totalScore = 0;
    public long weeklyScore = 0;
    public long seasonPoints = 0;

    // 统计
    public int games = 0;
    public int battleGames = 0;
    public int battleWins = 0;
    public int battleLosses = 0;
    public int totalLines = 0;
    public int totalTetris = 0;
    public int totalPlayMs = 0;
    public int usedPiecesMask = 0;
    public int maxCombo = 0;
    public int maxLinesInGame = 0;
    public int maxHardDropsInGame = 0;
    public int maxGameDurationMs = 0;
    public int currentWinStreak = 0;
    public int maxWinStreak = 0;
    public int currentStreak5000 = 0;
    public int bestStreak5000 = 0;
    public int currentStreak10000 = 0;
    public int bestStreak10000 = 0;
    public int totalItemsUsed = 0;
    public int settingsChanged = 0;
    public int linesAtMaxSpeed = 0;
    public int shares = 0;
    public int tetrisPieceMask = 0;
    public int themesPlayedMask = 0;
    public int precisionGames = 0;

    // 成就标记
    public boolean holidayLogin = false;
    public boolean comeback2000Win = false;
    public boolean reached18Win = false;
    public boolean symmetryClear = false;
    public boolean garbageKo = false;
    public boolean zeroScoreGame = false;
    public boolean lastSecondClear = false;
    public boolean firstClear10s = false;
    public boolean midnightGame = false;

    // 每日任务
    public String taskDate = "";
    public int taskClassicGames = 0;
    public int taskAnyGames = 0;
    public int taskWins = 0;
    public int taskLines = 0;
    public int taskTetris = 0;
    public int taskReached5000 = 0;
    public int taskClaimedMask = 0;

    // 激励视频
    public String adDate = "";
    public int adCoins = 0;
    public int adDiamonds = 0;

    // 周期标识
    public String weekKeyVal = "";
    public String seasonKeyVal = "";
    public String weeklyRewardWeek = "";
    public String seasonRewardKey = "";
    public String packLuxuryWeek = "";
    public String packSeasonKey = "";
    public boolean packStarterBought = false;
    public boolean packAdvBought = false;

    // 每日登录
    public int loginStreak = 0;
    public String lastLoginDate = "";
    public long weeklyFrameUntil = 0;

    // 昵称修改
    public int nameChanges = 0;
    public long lastNameChange = 0;

    // 设置
    public int bgm = 80;
    public int sfx = 70;
    public int vibration = 30;
    public boolean voice = true;
    public int sensitivity = 40;
    public int rotateDir = 0; // 0 顺时针, 1 逆时针
    public int buttonSize = 1; // 0 小, 1 中, 2 大
    public boolean ghost = true;
    public boolean grid = true;
    public boolean doubleTap = false;
    public boolean colorblind = false;
    public int brightness = 60;
    public int orientation = 0; // 0 竖屏, 1 横屏, 2 自动
    public int fontSize = 1; // 0 小, 1 中, 2 大

    // 收集
    public Set<String> ownedSkins = new HashSet<>();
    public Set<String> ownedFrames = new HashSet<>();
    public Set<String> ownedThemes = new HashSet<>();
    public Set<String> ownedAvatars = new HashSet<>();
    public Set<String> claimedAchievements = new HashSet<>();
    public Set<String> notifiedAchievements = new HashSet<>();
    public Set<String> friends = new HashSet<>();
    public Map<String, Integer> items = new HashMap<>();
    public List<Long> topScores = new ArrayList<>();

    public PlayerData(Context ctx) {
        prefs = ctx.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        load();
    }

    public static String today() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }

    public static String weekKey() {
        Calendar c = Calendar.getInstance();
        c.setFirstDayOfWeek(Calendar.MONDAY);
        c.setMinimalDaysInFirstWeek(4);
        return String.format(Locale.US, "%d-W%02d", c.get(Calendar.YEAR), c.get(Calendar.WEEK_OF_YEAR));
    }

    public static String seasonKey() {
        Calendar c = Calendar.getInstance();
        return c.get(Calendar.YEAR) + "-Q" + (c.get(Calendar.MONTH) / 3 + 1);
    }

    public static String yesterday() {
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DAY_OF_YEAR, -1);
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(c.getTime());
    }

    public void load() {
        ownedSkins = new HashSet<>(Collections.singletonList("skin_classic"));
        ownedFrames = new HashSet<>(Collections.singletonList("frame_default"));
        ownedThemes = new HashSet<>(Collections.singletonList("theme_dark"));
        ownedAvatars = new HashSet<>();
        claimedAchievements = new HashSet<>();
        notifiedAchievements = new HashSet<>();
        friends = new HashSet<>();
        items = new HashMap<>();
        topScores = new ArrayList<>();
        String s = prefs.getString("state", null);
        if (s == null) {
            resetDaily();
            return;
        }
        try {
            JSONObject o = new JSONObject(s);
            name = o.optString("name", name);
            avatar = o.optString("avatar", avatar);
            frame = o.optString("frame", frame);
            skin = o.optString("skin", skin);
            theme = o.optString("theme", theme);
            titleOverride = o.optString("titleOverride", titleOverride);

            level = o.optInt("level", level);
            exp = o.optLong("exp", exp);
            coins = o.optLong("coins", coins);
            diamonds = o.optLong("diamonds", diamonds);
            highScore = o.optLong("highScore", highScore);
            bestBattleScore = o.optLong("bestBattleScore", bestBattleScore);
            totalScore = o.optLong("totalScore", totalScore);
            weeklyScore = o.optLong("weeklyScore", weeklyScore);
            seasonPoints = o.optLong("seasonPoints", seasonPoints);

            games = o.optInt("games", games);
            battleGames = o.optInt("battleGames", battleGames);
            battleWins = o.optInt("battleWins", battleWins);
            battleLosses = o.optInt("battleLosses", battleLosses);
            totalLines = o.optInt("totalLines", totalLines);
            totalTetris = o.optInt("totalTetris", totalTetris);
            totalPlayMs = o.optInt("totalPlayMs", totalPlayMs);
            usedPiecesMask = o.optInt("usedPiecesMask", usedPiecesMask);
            maxCombo = o.optInt("maxCombo", maxCombo);
            maxLinesInGame = o.optInt("maxLinesInGame", maxLinesInGame);
            maxHardDropsInGame = o.optInt("maxHardDropsInGame", maxHardDropsInGame);
            maxGameDurationMs = o.optInt("maxGameDurationMs", maxGameDurationMs);
            currentWinStreak = o.optInt("currentWinStreak", currentWinStreak);
            maxWinStreak = o.optInt("maxWinStreak", maxWinStreak);
            currentStreak5000 = o.optInt("currentStreak5000", currentStreak5000);
            bestStreak5000 = o.optInt("bestStreak5000", bestStreak5000);
            currentStreak10000 = o.optInt("currentStreak10000", currentStreak10000);
            bestStreak10000 = o.optInt("bestStreak10000", bestStreak10000);
            totalItemsUsed = o.optInt("totalItemsUsed", totalItemsUsed);
            settingsChanged = o.optInt("settingsChanged", settingsChanged);
            linesAtMaxSpeed = o.optInt("linesAtMaxSpeed", linesAtMaxSpeed);
            shares = o.optInt("shares", shares);
            tetrisPieceMask = o.optInt("tetrisPieceMask", tetrisPieceMask);
            themesPlayedMask = o.optInt("themesPlayedMask", themesPlayedMask);
            precisionGames = o.optInt("precisionGames", precisionGames);

            holidayLogin = o.optBoolean("holidayLogin", holidayLogin);
            comeback2000Win = o.optBoolean("comeback2000Win", comeback2000Win);
            reached18Win = o.optBoolean("reached18Win", reached18Win);
            symmetryClear = o.optBoolean("symmetryClear", symmetryClear);
            garbageKo = o.optBoolean("garbageKo", garbageKo);
            zeroScoreGame = o.optBoolean("zeroScoreGame", zeroScoreGame);
            lastSecondClear = o.optBoolean("lastSecondClear", lastSecondClear);
            firstClear10s = o.optBoolean("firstClear10s", firstClear10s);
            midnightGame = o.optBoolean("midnightGame", midnightGame);

            taskDate = o.optString("taskDate", taskDate);
            taskClassicGames = o.optInt("taskClassicGames", taskClassicGames);
            taskAnyGames = o.optInt("taskAnyGames", taskAnyGames);
            taskWins = o.optInt("taskWins", taskWins);
            taskLines = o.optInt("taskLines", taskLines);
            taskTetris = o.optInt("taskTetris", taskTetris);
            taskReached5000 = o.optInt("taskReached5000", taskReached5000);
            taskClaimedMask = o.optInt("taskClaimedMask", taskClaimedMask);

            adDate = o.optString("adDate", adDate);
            adCoins = o.optInt("adCoins", adCoins);
            adDiamonds = o.optInt("adDiamonds", adDiamonds);

            weekKeyVal = o.optString("weekKeyVal", weekKeyVal);
            seasonKeyVal = o.optString("seasonKeyVal", seasonKeyVal);
            weeklyRewardWeek = o.optString("weeklyRewardWeek", weeklyRewardWeek);
            seasonRewardKey = o.optString("seasonRewardKey", seasonRewardKey);
            packLuxuryWeek = o.optString("packLuxuryWeek", packLuxuryWeek);
            packSeasonKey = o.optString("packSeasonKey", packSeasonKey);
            packStarterBought = o.optBoolean("packStarterBought", packStarterBought);
            packAdvBought = o.optBoolean("packAdvBought", packAdvBought);

            loginStreak = o.optInt("loginStreak", loginStreak);
            lastLoginDate = o.optString("lastLoginDate", lastLoginDate);
            weeklyFrameUntil = o.optLong("weeklyFrameUntil", weeklyFrameUntil);

            nameChanges = o.optInt("nameChanges", nameChanges);
            lastNameChange = o.optLong("lastNameChange", lastNameChange);

            bgm = o.optInt("bgm", bgm);
            sfx = o.optInt("sfx", sfx);
            vibration = o.optInt("vibration", vibration);
            voice = o.optBoolean("voice", voice);
            sensitivity = o.optInt("sensitivity", sensitivity);
            rotateDir = o.optInt("rotateDir", rotateDir);
            buttonSize = o.optInt("buttonSize", buttonSize);
            ghost = o.optBoolean("ghost", ghost);
            grid = o.optBoolean("grid", grid);
            doubleTap = o.optBoolean("doubleTap", doubleTap);
            colorblind = o.optBoolean("colorblind", colorblind);
            brightness = o.optInt("brightness", brightness);
            orientation = o.optInt("orientation", orientation);
            fontSize = o.optInt("fontSize", fontSize);

            Set<String> skins = readSet(o.optJSONArray("ownedSkins"));
            if (!skins.isEmpty()) ownedSkins = skins;
            Set<String> frames = readSet(o.optJSONArray("ownedFrames"));
            if (!frames.isEmpty()) ownedFrames = frames;
            Set<String> themes = readSet(o.optJSONArray("ownedThemes"));
            if (!themes.isEmpty()) ownedThemes = themes;
            ownedAvatars = readSet(o.optJSONArray("ownedAvatars"));
            claimedAchievements = readSet(o.optJSONArray("claimedAchievements"));
            notifiedAchievements = readSet(o.optJSONArray("notifiedAchievements"));
            friends = readSet(o.optJSONArray("friends"));

            JSONObject it = o.optJSONObject("items");
            if (it != null) {
                for (String id : ITEM_IDS) items.put(id, it.optInt(id, 0));
            } else {
                for (String id : ITEM_IDS) items.put(id, 0);
            }
            JSONArray ts = o.optJSONArray("topScores");
            if (ts != null) {
                for (int i = 0; i < ts.length(); i++) topScores.add(ts.optLong(i));
            }
        } catch (Exception e) {
            // 存档损坏时回退到默认值
        }
        for (String id : ITEM_IDS) {
            if (!items.containsKey(id)) items.put(id, 0);
        }
    }

    private static Set<String> readSet(JSONArray arr) {
        Set<String> set = new HashSet<>();
        if (arr != null) {
            for (int i = 0; i < arr.length(); i++) set.add(arr.optString(i));
        }
        return set;
    }

    public void save() {
        prefs.edit().putString("state", toJson().toString()).apply();
    }

    private JSONObject toJson() {
        JSONObject o = new JSONObject();
        try {
            o.put("name", name);
            o.put("avatar", avatar);
            o.put("frame", frame);
            o.put("skin", skin);
            o.put("theme", theme);
            o.put("titleOverride", titleOverride);

            o.put("level", level);
            o.put("exp", exp);
            o.put("coins", coins);
            o.put("diamonds", diamonds);
            o.put("highScore", highScore);
            o.put("bestBattleScore", bestBattleScore);
            o.put("totalScore", totalScore);
            o.put("weeklyScore", weeklyScore);
            o.put("seasonPoints", seasonPoints);

            o.put("games", games);
            o.put("battleGames", battleGames);
            o.put("battleWins", battleWins);
            o.put("battleLosses", battleLosses);
            o.put("totalLines", totalLines);
            o.put("totalTetris", totalTetris);
            o.put("totalPlayMs", totalPlayMs);
            o.put("usedPiecesMask", usedPiecesMask);
            o.put("maxCombo", maxCombo);
            o.put("maxLinesInGame", maxLinesInGame);
            o.put("maxHardDropsInGame", maxHardDropsInGame);
            o.put("maxGameDurationMs", maxGameDurationMs);
            o.put("currentWinStreak", currentWinStreak);
            o.put("maxWinStreak", maxWinStreak);
            o.put("currentStreak5000", currentStreak5000);
            o.put("bestStreak5000", bestStreak5000);
            o.put("currentStreak10000", currentStreak10000);
            o.put("bestStreak10000", bestStreak10000);
            o.put("totalItemsUsed", totalItemsUsed);
            o.put("settingsChanged", settingsChanged);
            o.put("linesAtMaxSpeed", linesAtMaxSpeed);
            o.put("shares", shares);
            o.put("tetrisPieceMask", tetrisPieceMask);
            o.put("themesPlayedMask", themesPlayedMask);
            o.put("precisionGames", precisionGames);

            o.put("holidayLogin", holidayLogin);
            o.put("comeback2000Win", comeback2000Win);
            o.put("reached18Win", reached18Win);
            o.put("symmetryClear", symmetryClear);
            o.put("garbageKo", garbageKo);
            o.put("zeroScoreGame", zeroScoreGame);
            o.put("lastSecondClear", lastSecondClear);
            o.put("firstClear10s", firstClear10s);
            o.put("midnightGame", midnightGame);

            o.put("taskDate", taskDate);
            o.put("taskClassicGames", taskClassicGames);
            o.put("taskAnyGames", taskAnyGames);
            o.put("taskWins", taskWins);
            o.put("taskLines", taskLines);
            o.put("taskTetris", taskTetris);
            o.put("taskReached5000", taskReached5000);
            o.put("taskClaimedMask", taskClaimedMask);

            o.put("adDate", adDate);
            o.put("adCoins", adCoins);
            o.put("adDiamonds", adDiamonds);

            o.put("weekKeyVal", weekKeyVal);
            o.put("seasonKeyVal", seasonKeyVal);
            o.put("weeklyRewardWeek", weeklyRewardWeek);
            o.put("seasonRewardKey", seasonRewardKey);
            o.put("packLuxuryWeek", packLuxuryWeek);
            o.put("packSeasonKey", packSeasonKey);
            o.put("packStarterBought", packStarterBought);
            o.put("packAdvBought", packAdvBought);

            o.put("loginStreak", loginStreak);
            o.put("lastLoginDate", lastLoginDate);
            o.put("weeklyFrameUntil", weeklyFrameUntil);

            o.put("nameChanges", nameChanges);
            o.put("lastNameChange", lastNameChange);

            o.put("bgm", bgm);
            o.put("sfx", sfx);
            o.put("vibration", vibration);
            o.put("voice", voice);
            o.put("sensitivity", sensitivity);
            o.put("rotateDir", rotateDir);
            o.put("buttonSize", buttonSize);
            o.put("ghost", ghost);
            o.put("grid", grid);
            o.put("doubleTap", doubleTap);
            o.put("colorblind", colorblind);
            o.put("brightness", brightness);
            o.put("orientation", orientation);
            o.put("fontSize", fontSize);

            o.put("ownedSkins", new JSONArray(ownedSkins));
            o.put("ownedFrames", new JSONArray(ownedFrames));
            o.put("ownedThemes", new JSONArray(ownedThemes));
            o.put("ownedAvatars", new JSONArray(ownedAvatars));
            o.put("claimedAchievements", new JSONArray(claimedAchievements));
            o.put("notifiedAchievements", new JSONArray(notifiedAchievements));
            o.put("friends", new JSONArray(friends));

            JSONObject it = new JSONObject();
            for (String id : ITEM_IDS) it.put(id, getItem(id));
            o.put("items", it);

            JSONArray ts = new JSONArray();
            for (Long v : topScores) ts.put(v);
            o.put("topScores", ts);
        } catch (JSONException ignored) {
        }
        return o;
    }

    public String exportJson() {
        save();
        return toJson().toString();
    }

    public boolean importJson(String json) {
        try {
            JSONObject o = new JSONObject(json);
            if (!o.has("name")) return false;
            prefs.edit().putString("state", json).apply();
            load();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /* ------------------------- 基础计算 ------------------------- */

    public int expNeeded(int lvl) {
        return (int) Math.round(100.0 * Math.pow(Math.max(1, lvl), 1.5));
    }

    public int expNeeded() {
        return expNeeded(level);
    }

    public int addExp(long delta) {
        int before = level;
        exp += Math.max(0, delta);
        while (exp >= expNeeded(level)) {
            exp -= expNeeded(level);
            level++;
        }
        return level - before;
    }

    public void addCoins(long n) {
        coins += n;
    }

    public void addDiamonds(long n) {
        diamonds += n;
    }

    public boolean spendCoins(long n) {
        if (coins < n) return false;
        coins -= n;
        return true;
    }

    public boolean spendDiamonds(long n) {
        if (diamonds < n) return false;
        diamonds -= n;
        return true;
    }

    public int getItem(String id) {
        Integer v = items.get(id);
        return v == null ? 0 : v;
    }

    public void addItem(String id, int n) {
        items.put(id, Math.max(0, getItem(id) + n));
    }

    public boolean useItem(String id) {
        int n = getItem(id);
        if (n <= 0) return false;
        items.put(id, n - 1);
        totalItemsUsed++;
        return true;
    }

    public void addTopScore(long score) {
        topScores.add(score);
        Collections.sort(topScores, Collections.reverseOrder());
        while (topScores.size() > 10) topScores.remove(topScores.size() - 1);
    }

    public String getTitle() {
        if (titleOverride != null && !titleOverride.isEmpty()) return titleOverride;
        if (totalLines >= 5000) return "消除大师";
        if (totalLines >= 1000) return "消除专家";
        if (totalLines >= 100) return "消除爱好者";
        if (totalLines >= 20) return "初出茅庐";
        return "新手上路";
    }

    public int ownedSkinCount() {
        int n = 0;
        for (String id : SKIN_IDS) if (ownedSkins.contains(id)) n++;
        return n;
    }

    public int ownedFrameCount() {
        int n = 0;
        for (String id : FRAME_IDS) if (ownedFrames.contains(id)) n++;
        return n;
    }

    public int ownedThemeCount() {
        int n = 0;
        for (String id : THEME_IDS) if (ownedThemes.contains(id)) n++;
        return n;
    }

    public int totalProductsOwned() {
        return ownedSkinCount() + ownedFrameCount() + ownedThemeCount();
    }

    public boolean isFrameUsable(String id) {
        if (!ownedFrames.contains(id)) {
            if ("frame_weekly".equals(id)) return weeklyFrameUntil > System.currentTimeMillis();
            return false;
        }
        if ("frame_weekly".equals(id)) return weeklyFrameUntil > System.currentTimeMillis();
        return true;
    }

    public String activeFrame() {
        String id = frame;
        if ("frame_default".equals(id)) return id;
        if ("frame_weekly".equals(id)) {
            return weeklyFrameUntil > System.currentTimeMillis() && ownedFrames.contains(id) ? id : "frame_default";
        }
        if (id.startsWith("frame_") && ownedFrames.contains(id)) return id;
        return "frame_default";
    }

    /* ------------------------- 每日/每周/赛季 ------------------------- */

    public void resetDaily() {
        boolean changed = false;
        String today = today();
        if (!today.equals(taskDate)) {
            taskDate = today;
            taskClassicGames = 0;
            taskAnyGames = 0;
            taskWins = 0;
            taskLines = 0;
            taskTetris = 0;
            taskReached5000 = 0;
            taskClaimedMask = 0;
            changed = true;
        }
        if (!today.equals(adDate)) {
            adDate = today;
            adCoins = 0;
            adDiamonds = 0;
            changed = true;
        }
        String wk = weekKey();
        if (!wk.equals(weekKeyVal)) {
            weekKeyVal = wk;
            weeklyScore = 0;
            changed = true;
        }
        String sk = seasonKey();
        if (!sk.equals(seasonKeyVal)) {
            seasonKeyVal = sk;
            seasonPoints = 0;
            changed = true;
        }
        if (changed) save();
    }

    public String claimDaily() {
        String today = today();
        if (today.equals(lastLoginDate)) return null;
        if (yesterday().equals(lastLoginDate)) {
            loginStreak++;
        } else {
            loginStreak = 1;
        }
        if (loginStreak > 7) loginStreak = 1;
        lastLoginDate = today;
        String text;
        switch (loginStreak) {
            case 1:
                addItem("slow", 1);
                text = "减速器×1";
                break;
            case 2:
                addItem("freeze", 1);
                text = "冻结器×1";
                break;
            case 3:
                addItem("bomb", 1);
                text = "清行炸弹×1";
                break;
            case 4:
                addItem("shield", 1);
                text = "护盾×1";
                break;
            case 5:
                addItem("double", 1);
                text = "双倍积分卡×1";
                break;
            case 6:
                addItem("attack2", 1);
                text = "干扰加倍器×1";
                break;
            default:
                addItem("time", 1);
                addDiamonds(20);
                text = "时间延长器×1 + 钻石×20";
                break;
        }
        save();
        return "第" + loginStreak + "天登录奖励：" + text;
    }

    public static String streakRewardText(int day) {
        switch (day) {
            case 1:
                return "减速器×1";
            case 2:
                return "冻结器×1";
            case 3:
                return "清行炸弹×1";
            case 4:
                return "护盾×1";
            case 5:
                return "双倍积分卡×1";
            case 6:
                return "干扰加倍器×1";
            default:
                return "时间延长器×1 + 钻石×20";
        }
    }

    public void addGameToTasks(boolean battle, int score, int lines, int tetris, boolean win) {
        if (!battle) taskClassicGames++;
        taskAnyGames++;
        if (win) taskWins++;
        taskLines += lines;
        taskTetris += tetris;
        if (score >= 5000) taskReached5000++;
    }

    public static boolean isHoliday() {
        Calendar c = Calendar.getInstance();
        int m = c.get(Calendar.MONTH) + 1;
        int d = c.get(Calendar.DAY_OF_MONTH);
        if ((m == 1 && d == 1) || (m == 5 && d == 1) || (m == 10 && d == 1) || (m == 12 && d == 25)) return true;
        int y = c.get(Calendar.YEAR);
        String md = String.format(Locale.US, "%02d-%02d", m, d);
        if (y == 2026 && "02-17".equals(md)) return true;
        if (y == 2027 && "02-06".equals(md)) return true;
        if (y == 2028 && "01-26".equals(md)) return true;
        if (y == 2029 && "02-13".equals(md)) return true;
        if (y == 2030 && "02-03".equals(md)) return true;
        return false;
    }
}
