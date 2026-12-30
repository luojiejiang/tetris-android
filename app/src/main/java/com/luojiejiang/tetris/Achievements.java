package com.luojiejiang.tetris;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** 78 个成就的定义、进度计算与领取。 */
public class Achievements {
    public static class Achievement {
        public final String id, name, condition, rarity;
        public final int coins, diamonds;

        Achievement(String id, String name, String condition, String rarity, int coins, int diamonds) {
            this.id = id;
            this.name = name;
            this.condition = condition;
            this.rarity = rarity;
            this.coins = coins;
            this.diamonds = diamonds;
        }

        public String category() {
            return categoryName(id.charAt(0));
        }

        public String rewardText() {
            StringBuilder sb = new StringBuilder();
            if (coins > 0) sb.append("金币 ").append(coins);
            if (diamonds > 0) {
                if (sb.length() > 0) sb.append(" + ");
                sb.append("钻石 ").append(diamonds);
            }
            return sb.toString();
        }
    }

    public static final List<Achievement> ALL = new ArrayList<>();

    private static void add(String id, String name, String condition, String rarity, int coins, int diamonds) {
        ALL.add(new Achievement(id, name, condition, rarity, coins, diamonds));
    }

    static {
        // 入门成就 (8)
        add("A001", "初次尝试", "完成第一局游戏", "普通", 100, 0);
        add("A002", "渐入佳境", "累计消除10行", "普通", 150, 0);
        add("A003", "小试牛刀", "单局得分超过1000分", "普通", 200, 0);
        add("A004", "初识方块", "使用过所有7种方块", "普通", 150, 0);
        add("A005", "快速反应", "单局游戏时长超过3分钟", "普通", 200, 0);
        add("A006", "连续消除", "单局完成3次连击", "稀有", 250, 0);
        add("A007", "第一次Tetris", "完成第一次四行消除", "稀有", 200, 10);
        add("A008", "设置达人", "修改过3项设置", "普通", 250, 10);

        // 消除成就 (12)
        add("B001", "消除新手", "累计消除50行", "普通", 300, 0);
        add("B002", "消除学徒", "累计消除100行", "普通", 400, 0);
        add("B003", "消除熟手", "累计消除500行", "稀有", 600, 0);
        add("B004", "消除专家", "累计消除1000行", "稀有", 800, 0);
        add("B005", "消除大师", "累计消除5000行", "史诗", 1500, 30);
        add("B006", "消除宗师", "累计消除10000行", "史诗", 2000, 50);
        add("B007", "消除传奇", "累计消除50000行", "传说", 3000, 70);
        add("B008", "单局消除王", "单局消除50行", "稀有", 500, 0);
        add("B009", "单局消除神", "单局消除100行", "史诗", 800, 20);
        add("B010", "Tetris新手", "累计完成5次Tetris", "普通", 300, 0);
        add("B011", "Tetris专家", "累计完成50次Tetris", "稀有", 800, 30);
        add("B012", "Tetris大师", "累计完成500次Tetris", "史诗", 2000, 80);

        // 得分成就 (10)
        add("C001", "千分达人", "单局得分超过1,000", "普通", 200, 0);
        add("C002", "万分高手", "单局得分超过10,000", "稀有", 500, 0);
        add("C003", "五万豪杰", "单局得分超过50,000", "稀有", 800, 20);
        add("C004", "十万传奇", "单局得分超过100,000", "史诗", 1500, 50);
        add("C005", "五十万神话", "单局得分超过500,000", "传说", 2500, 80);
        add("C006", "百万传说", "单局得分超过1,000,000", "传说", 3000, 100);
        add("C007", "稳定发挥", "连续3局得分超过5,000", "普通", 400, 0);
        add("C008", "持续高分", "连续5局得分超过10,000", "稀有", 800, 30);
        add("C009", "完美连击", "单局达到10连击", "稀有", 600, 20);
        add("C010", "连击之神", "单局达到20连击", "史诗", 1200, 50);

        // 对战成就 (12)
        add("D001", "对战新人", "完成第一场对战", "普通", 100, 0);
        add("D002", "对战熟手", "完成10场对战", "普通", 300, 0);
        add("D003", "对战达人", "完成50场对战", "稀有", 600, 0);
        add("D004", "对战专家", "完成100场对战", "稀有", 1000, 30);
        add("D005", "对战大师", "完成500场对战", "史诗", 2000, 80);
        add("D006", "首战告捷", "赢得第一场对战", "普通", 200, 0);
        add("D007", "常胜将军", "赢得10场对战", "稀有", 500, 0);
        add("D008", "百胜王者", "赢得100场对战", "史诗", 1500, 50);
        add("D009", "千胜传说", "赢得1000场对战", "传说", 3000, 100);
        add("D010", "三连胜", "对战3连胜", "普通", 300, 10);
        add("D011", "五连胜", "对战5连胜", "稀有", 600, 30);
        add("D012", "十连胜", "对战10连胜", "史诗", 1500, 80);

        // 等级成就 (8)
        add("E001", "初出茅庐", "达到Lv.5", "普通", 200, 0);
        add("E002", "小有名气", "达到Lv.10", "普通", 400, 0);
        add("E003", "渐露锋芒", "达到Lv.20", "稀有", 600, 0);
        add("E004", "声名鹊起", "达到Lv.30", "稀有", 800, 20);
        add("E005", "名扬四海", "达到Lv.40", "史诗", 1000, 30);
        add("E006", "登峰造极", "达到Lv.50", "史诗", 1500, 50);
        add("E007", "一代宗师", "达到Lv.75", "传说", 2000, 80);
        add("E008", "天下无双", "达到Lv.100", "传说", 3000, 100);

        // 收集成就 (10)
        add("F001", "初具收藏", "拥有3个方块皮肤", "普通", 200, 0);
        add("F002", "收藏爱好者", "拥有5个方块皮肤", "普通", 400, 0);
        add("F003", "收藏达人", "拥有全部8个方块皮肤", "稀有", 600, 0);
        add("F004", "收藏大师", "拥有所有方块皮肤", "史诗", 1000, 50);
        add("F005", "框框收集者", "拥有5个头像框", "普通", 300, 0);
        add("F006", "主题爱好者", "拥有3个背景主题", "普通", 300, 0);
        add("F007", "主题大师", "拥有所有背景主题", "稀有", 800, 30);
        add("F008", "道具收藏家", "累计使用10个道具", "普通", 400, 0);
        add("F009", "道具达人", "累计使用100个道具", "稀有", 800, 50);
        add("F010", "全能收藏家", "解锁所有商品", "传说", 2000, 150);

        // 特殊成就 (10)
        add("G001", "极限速度", "在最高速度下消除10行", "史诗", 800, 30);
        add("G002", "绝地反击", "对战模式中从落后2000分反超获胜", "稀有", 500, 20);
        add("G003", "完美开局", "前10秒内完成第一次消除", "普通", 300, 0);
        add("G004", "险中求胜", "堆叠高度达到18行后仍获胜", "稀有", 600, 30);
        add("G005", "快如闪电", "单局使用硬降超过30次", "普通", 400, 0);
        add("G006", "精准操作", "单局没有错误放置", "史诗", 800, 40);
        add("G007", "时间管理", "单局游戏时间超过30分钟", "史诗", 1000, 50);
        add("G008", "多面手", "使用过所有背景主题进行游戏", "稀有", 500, 20);
        add("G009", "社交达人", "添加10个好友", "普通", 300, 0);
        add("G010", "分享达人", "分享成绩10次", "普通", 300, 0);

        // 隐藏成就 (8)
        add("H001", "午夜玩家", "在凌晨0-4点完成一局游戏", "稀有", 500, 0);
        add("H002", "节日快乐", "在特定节日登录游戏", "稀有", 0, 50);
        add("H003", "完美对称", "单局完成左右对称的消除", "史诗", 800, 30);
        add("H004", "七色连击", "使用所有7种方块各完成一次Tetris", "传说", 1000, 80);
        add("H005", "一击必杀", "对战模式中一次干扰使对手失败", "稀有", 600, 30);
        add("H006", "零分失败", "以0分结束游戏", "搞笑", 100, 0);
        add("H007", "千钧一发", "在游戏结束前1秒完成消除存活", "史诗", 700, 30);
        add("H008", "不败神话", "连续赢得20场对战", "传说", 2000, 100);
    }

    public static String categoryName(char c) {
        switch (c) {
            case 'A':
                return "入门";
            case 'B':
                return "消除";
            case 'C':
                return "得分";
            case 'D':
                return "对战";
            case 'E':
                return "等级";
            case 'F':
                return "收集";
            case 'G':
                return "特殊";
            default:
                return "隐藏";
        }
    }

    public static Achievement byId(String id) {
        for (Achievement a : ALL) if (a.id.equals(id)) return a;
        return null;
    }

    public static int[] progress(PlayerData d, String id) {
        int cur = 0, target = 1;
        switch (id) {
            case "A001":
                cur = d.games >= 1 ? 1 : 0;
                break;
            case "A002":
                cur = d.totalLines;
                target = 10;
                break;
            case "A003":
                cur = (int) Math.min(d.highScore, Integer.MAX_VALUE);
                target = 1000;
                break;
            case "A004":
                cur = Integer.bitCount(d.usedPiecesMask & 0x7F);
                target = 7;
                break;
            case "A005":
                cur = d.maxGameDurationMs;
                target = 180000;
                break;
            case "A006":
                cur = d.maxCombo;
                target = 3;
                break;
            case "A007":
                cur = d.totalTetris >= 1 ? 1 : 0;
                break;
            case "A008":
                cur = d.settingsChanged;
                target = 3;
                break;
            case "B001":
                cur = d.totalLines;
                target = 50;
                break;
            case "B002":
                cur = d.totalLines;
                target = 100;
                break;
            case "B003":
                cur = d.totalLines;
                target = 500;
                break;
            case "B004":
                cur = d.totalLines;
                target = 1000;
                break;
            case "B005":
                cur = d.totalLines;
                target = 5000;
                break;
            case "B006":
                cur = d.totalLines;
                target = 10000;
                break;
            case "B007":
                cur = d.totalLines;
                target = 50000;
                break;
            case "B008":
                cur = d.maxLinesInGame;
                target = 50;
                break;
            case "B009":
                cur = d.maxLinesInGame;
                target = 100;
                break;
            case "B010":
                cur = d.totalTetris;
                target = 5;
                break;
            case "B011":
                cur = d.totalTetris;
                target = 50;
                break;
            case "B012":
                cur = d.totalTetris;
                target = 500;
                break;
            case "C001":
                cur = (int) Math.min(d.highScore, Integer.MAX_VALUE);
                target = 1000;
                break;
            case "C002":
                cur = (int) Math.min(d.highScore, Integer.MAX_VALUE);
                target = 10000;
                break;
            case "C003":
                cur = (int) Math.min(d.highScore, Integer.MAX_VALUE);
                target = 50000;
                break;
            case "C004":
                cur = (int) Math.min(d.highScore, Integer.MAX_VALUE);
                target = 100000;
                break;
            case "C005":
                cur = (int) Math.min(d.highScore, Integer.MAX_VALUE);
                target = 500000;
                break;
            case "C006":
                cur = (int) Math.min(d.highScore, Integer.MAX_VALUE);
                target = 1000000;
                break;
            case "C007":
                cur = d.bestStreak5000;
                target = 3;
                break;
            case "C008":
                cur = d.bestStreak10000;
                target = 5;
                break;
            case "C009":
                cur = d.maxCombo;
                target = 10;
                break;
            case "C010":
                cur = d.maxCombo;
                target = 20;
                break;
            case "D001":
                cur = d.battleGames >= 1 ? 1 : 0;
                break;
            case "D002":
                cur = d.battleGames;
                target = 10;
                break;
            case "D003":
                cur = d.battleGames;
                target = 50;
                break;
            case "D004":
                cur = d.battleGames;
                target = 100;
                break;
            case "D005":
                cur = d.battleGames;
                target = 500;
                break;
            case "D006":
                cur = d.battleWins >= 1 ? 1 : 0;
                break;
            case "D007":
                cur = d.battleWins;
                target = 10;
                break;
            case "D008":
                cur = d.battleWins;
                target = 100;
                break;
            case "D009":
                cur = d.battleWins;
                target = 1000;
                break;
            case "D010":
                cur = d.maxWinStreak;
                target = 3;
                break;
            case "D011":
                cur = d.maxWinStreak;
                target = 5;
                break;
            case "D012":
                cur = d.maxWinStreak;
                target = 10;
                break;
            case "E001":
                cur = d.level;
                target = 5;
                break;
            case "E002":
                cur = d.level;
                target = 10;
                break;
            case "E003":
                cur = d.level;
                target = 20;
                break;
            case "E004":
                cur = d.level;
                target = 30;
                break;
            case "E005":
                cur = d.level;
                target = 40;
                break;
            case "E006":
                cur = d.level;
                target = 50;
                break;
            case "E007":
                cur = d.level;
                target = 75;
                break;
            case "E008":
                cur = d.level;
                target = 100;
                break;
            case "F001":
                cur = d.ownedSkinCount();
                target = 3;
                break;
            case "F002":
                cur = d.ownedSkinCount();
                target = 5;
                break;
            case "F003":
                cur = d.ownedSkinCount();
                target = 8;
                break;
            case "F004":
                cur = d.ownedSkinCount();
                target = 8;
                break;
            case "F005":
                cur = d.ownedFrameCount();
                target = 5;
                break;
            case "F006":
                cur = d.ownedThemeCount();
                target = 3;
                break;
            case "F007":
                cur = d.ownedThemeCount();
                target = 6;
                break;
            case "F008":
                cur = d.totalItemsUsed;
                target = 10;
                break;
            case "F009":
                cur = d.totalItemsUsed;
                target = 100;
                break;
            case "F010":
                cur = d.totalProductsOwned();
                target = 21;
                break;
            case "G001":
                cur = d.linesAtMaxSpeed;
                target = 10;
                break;
            case "G002":
                cur = d.comeback2000Win ? 1 : 0;
                break;
            case "G003":
                cur = d.firstClear10s ? 1 : 0;
                break;
            case "G004":
                cur = d.reached18Win ? 1 : 0;
                break;
            case "G005":
                cur = d.maxHardDropsInGame;
                target = 31;
                break;
            case "G006":
                cur = d.precisionGames >= 1 ? 1 : 0;
                break;
            case "G007":
                cur = d.maxGameDurationMs;
                target = 1800000;
                break;
            case "G008":
                cur = Integer.bitCount(d.themesPlayedMask & 0x3F);
                target = 6;
                break;
            case "G009":
                cur = d.friends.size();
                target = 10;
                break;
            case "G010":
                cur = d.shares;
                target = 10;
                break;
            case "H001":
                cur = d.midnightGame ? 1 : 0;
                break;
            case "H002":
                cur = d.holidayLogin ? 1 : 0;
                break;
            case "H003":
                cur = d.symmetryClear ? 1 : 0;
                break;
            case "H004":
                cur = Integer.bitCount(d.tetrisPieceMask & 0x7F);
                target = 7;
                break;
            case "H005":
                cur = d.garbageKo ? 1 : 0;
                break;
            case "H006":
                cur = d.zeroScoreGame ? 1 : 0;
                break;
            case "H007":
                cur = d.lastSecondClear ? 1 : 0;
                break;
            case "H008":
                cur = d.maxWinStreak;
                target = 20;
                break;
            default:
                break;
        }
        return new int[]{Math.max(0, Math.min(cur, target)), target};
    }

    public static boolean isCompleted(PlayerData d, String id) {
        int[] p = progress(d, id);
        return p[0] >= p[1] && p[1] > 0;
    }

    public static String progressText(PlayerData d, String id) {
        int[] p = progress(d, id);
        switch (id) {
            case "A005":
                return formatDuration(p[0]) + " / 3分钟";
            case "G007":
                return formatDuration(p[0]) + " / 30分钟";
            default:
                if (p[1] == 1) return p[0] >= 1 ? "已完成" : "未完成";
                return p[0] + " / " + p[1];
        }
    }

    public static String formatDuration(long ms) {
        long totalSec = ms / 1000;
        long m = totalSec / 60;
        long s = totalSec % 60;
        if (m >= 60) return String.format(Locale.US, "%d:%02d:%02d", m / 60, m % 60, s);
        return String.format(Locale.US, "%d:%02d", m, s);
    }

    /** 领取成就奖励；成功返回对应成就，失败返回 null。 */
    public static Achievement claim(PlayerData d, String id) {
        Achievement a = byId(id);
        if (a == null || d.claimedAchievements.contains(id)) return null;
        if (!isCompleted(d, id)) return null;
        d.claimedAchievements.add(id);
        d.notifiedAchievements.add(id);
        d.addCoins(a.coins);
        d.addDiamonds(a.diamonds);
        d.save();
        return a;
    }

    /** 找出新完成但尚未提示过的成就，并加入 notified 集合（不自动领取）。 */
    public static List<Achievement> takeNewlyCompleted(PlayerData d) {
        List<Achievement> list = new ArrayList<>();
        boolean changed = false;
        for (Achievement a : ALL) {
            if (isCompleted(d, a.id) && !d.notifiedAchievements.contains(a.id) && !d.claimedAchievements.contains(a.id)) {
                list.add(a);
                d.notifiedAchievements.add(a.id);
                changed = true;
            }
        }
        if (changed) d.save();
        return list;
    }
}
