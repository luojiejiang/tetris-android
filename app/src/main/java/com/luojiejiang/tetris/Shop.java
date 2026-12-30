package com.luojiejiang.tetris;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** 商店、礼包、道具与充值档位的数据和购买逻辑。 */
public class Shop {
    public static class Product {
        public final String id, name, desc, kind, rarity;
        public final long price;
        public final boolean diamond;

        Product(String id, String name, String desc, String kind, long price, boolean diamond, String rarity) {
            this.id = id;
            this.name = name;
            this.desc = desc;
            this.kind = kind;
            this.price = price;
            this.diamond = diamond;
            this.rarity = rarity;
        }

        public String priceText() {
            if (price <= 0) return "默认";
            return (diamond ? "钻石 " : "金币 ") + price;
        }
    }

    public static class Bundle {
        public final String id, name, content, origin, limit, desc;
        public final long price;
        public final boolean diamond;

        Bundle(String id, String name, String content, String origin, long price, boolean diamond, String limit, String desc) {
            this.id = id;
            this.name = name;
            this.content = content;
            this.origin = origin;
            this.price = price;
            this.diamond = diamond;
            this.limit = limit;
            this.desc = desc;
        }

        public String priceText() {
            return (diamond ? "钻石 " : "金币 ") + price;
        }
    }

    public static class ItemDef {
        public final String id, name, desc;
        public final long price;
        public final boolean diamond;

        ItemDef(String id, String name, String desc, long price, boolean diamond) {
            this.id = id;
            this.name = name;
            this.desc = desc;
            this.price = price;
            this.diamond = diamond;
        }

        public String priceText() {
            return (diamond ? "钻石 " : "金币 ") + price;
        }
    }

    public static class Recharge {
        public final long priceYuan, diamonds, bonus;

        Recharge(long priceYuan, long diamonds, long bonus) {
            this.priceYuan = priceYuan;
            this.diamonds = diamonds;
            this.bonus = bonus;
        }

        public String title() {
            return "¥" + priceYuan + "  " + diamonds + "钻石" + (bonus > 0 ? " (+" + bonus + ")" : "");
        }
    }

    public static final List<Product> SKINS = new ArrayList<>();
    public static final List<Product> FRAMES = new ArrayList<>();
    public static final List<Product> THEMES = new ArrayList<>();
    public static final List<Product> AVATARS = new ArrayList<>();
    public static final List<Bundle> BUNDLES = new ArrayList<>();
    public static final List<ItemDef> ITEMS = new ArrayList<>();
    public static final List<Recharge> RECHARGES = new ArrayList<>();

    static {
        SKINS.add(new Product("skin_classic", "经典方块", "无", "skin", 0, false, "普通"));
        SKINS.add(new Product("skin_neon", "霓虹方块", "发光效果", "skin", 500, false, "稀有"));
        SKINS.add(new Product("skin_candy", "糖果方块", "半透明果冻质感", "skin", 50, true, "稀有"));
        SKINS.add(new Product("skin_gold", "黄金方块", "金属光泽+粒子", "skin", 100, true, "史诗"));
        SKINS.add(new Product("skin_dark", "暗黑方块", "暗色+红眼", "skin", 1000, false, "史诗"));
        SKINS.add(new Product("skin_pixel", "像素方块", "复古像素风格", "skin", 80, true, "稀有"));
        SKINS.add(new Product("skin_rainbow", "彩虹方块", "颜色渐变流动", "skin", 200, true, "传说"));
        SKINS.add(new Product("skin_crystal", "水晶方块", "透明水晶+折射", "skin", 300, true, "传说"));

        FRAMES.add(new Product("frame_default", "默认边框", "灰色简约", "frame", 0, false, "普通"));
        FRAMES.add(new Product("frame_bronze", "青铜框", "青铜色", "frame", 300, false, "普通"));
        FRAMES.add(new Product("frame_silver", "白银框", "银色闪光", "frame", 500, false, "普通"));
        FRAMES.add(new Product("frame_gold", "黄金框", "金色华丽", "frame", 800, false, "稀有"));
        FRAMES.add(new Product("frame_diamond", "钻石框", "钻石镶嵌", "frame", 150, true, "稀有"));
        FRAMES.add(new Product("frame_fire", "火焰框", "动态火焰", "frame", 100, true, "史诗"));
        FRAMES.add(new Product("frame_starry", "星空框", "星空闪烁", "frame", 200, true, "史诗"));

        THEMES.add(new Product("theme_dark", "经典黑", "纯黑背景", "theme", 0, false, "普通"));
        THEMES.add(new Product("theme_star", "星空蓝", "深蓝渐变+星星", "theme", 600, false, "普通"));
        THEMES.add(new Product("theme_forest", "森林绿", "护眼绿色", "theme", 600, false, "普通"));
        THEMES.add(new Product("theme_sakura", "樱花粉", "浪漫粉色", "theme", 80, true, "稀有"));
        THEMES.add(new Product("theme_cyber", "赛博朋克", "霓虹都市风", "theme", 150, true, "史诗"));
        THEMES.add(new Product("theme_ocean", "海洋世界", "蓝色海洋+气泡", "theme", 120, true, "稀有"));

        // 特殊表情头像（基础动物头像免费，特殊头像通过商城获取）
        AVATARS.add(new Product("avatar_crown", "👑 皇冠", "特殊表情头像", "avatar", 120, true, "稀有"));
        AVATARS.add(new Product("avatar_fire", "🔥 火焰", "特殊表情头像", "avatar", 80, true, "稀有"));
        AVATARS.add(new Product("avatar_star", "🌟 星光", "特殊表情头像", "avatar", 100, true, "稀有"));
        AVATARS.add(new Product("avatar_cool", "😎 酷盖", "特殊表情头像", "avatar", 60, true, "普通"));

        BUNDLES.add(new Bundle("starter", "新手礼包", "500金币 + 1个减速器", "原价 800金币", 500, false, "限购 1 次", "适合刚入门的玩家"));
        BUNDLES.add(new Bundle("adv", "进阶礼包", "2000金币 + 霓虹皮肤", "原价 3000金币", 2000, false, "限购 1 次", "带走发光皮肤"));
        BUNDLES.add(new Bundle("luxury", "豪华礼包", "5000金币 + 500钻石 + 黄金皮肤", "原价 8000金币", 5000, false, "每周限购 1 次", "每周重置"));
        BUNDLES.add(new Bundle("season", "赛季礼包", "3000金币 + 赛季限定头像框", "限时礼包", 200, true, "每赛季 1 次", "赛季专属"));

        ITEMS.add(new ItemDef("slow", "减速器", "30秒内方块下落速度减半，每局限用2个", 100, false));
        ITEMS.add(new ItemDef("bomb", "清行炸弹", "清除底部3行，每局限用1个，按3消计分并影响连击", 200, false));
        ITEMS.add(new ItemDef("freeze", "冻结器", "冻结5秒，期间可移动/旋转，每局限用2个，冷却10秒", 150, false));
        ITEMS.add(new ItemDef("double", "双倍积分卡", "60秒内所有得分×2，每局限用1个", 30, true));
        ITEMS.add(new ItemDef("shield", "护盾", "抵挡1次任意行数干扰，每局限用1个", 50, true));
        ITEMS.add(new ItemDef("attack2", "干扰加倍器", "30秒内造成的干扰行数×2（上限6行），每局限用1个", 80, true));
        ITEMS.add(new ItemDef("time", "时间延长器", "倒计时结束前使用，目标时间+30秒，每局限用1个", 40, true));

        RECHARGES.add(new Recharge(6, 60, 0));
        RECHARGES.add(new Recharge(30, 300, 30));
        RECHARGES.add(new Recharge(68, 680, 100));
        RECHARGES.add(new Recharge(128, 1280, 250));
        RECHARGES.add(new Recharge(328, 3280, 800));
        RECHARGES.add(new Recharge(648, 6480, 2000));
    }

    public static List<Product> allProducts() {
        List<Product> all = new ArrayList<>();
        all.addAll(SKINS);
        all.addAll(FRAMES);
        all.addAll(THEMES);
        return all;
    }

    public static boolean isOwned(PlayerData d, Product p) {
        switch (p.kind) {
            case "skin":
                return d.ownedSkins.contains(p.id);
            case "frame":
                return d.ownedFrames.contains(p.id);
            case "theme":
                return d.ownedThemes.contains(p.id);
            case "avatar":
                return d.ownedAvatars.contains(p.id);
            default:
                return false;
        }
    }

    public static String avatarEmoji(String id) {
        if ("avatar_crown".equals(id)) return "👑";
        if ("avatar_fire".equals(id)) return "🔥";
        if ("avatar_star".equals(id)) return "🌟";
        if ("avatar_cool".equals(id)) return "😎";
        return id;
    }

    /** 购买或装备商品。返回提示文本。 */
    public static String buyOrEquip(PlayerData d, Product p) {
        if (isOwned(d, p)) {
            equip(d, p);
            d.save();
            return "已装备 " + p.name;
        }
        if (p.price > 0) {
            boolean ok = p.diamond ? d.spendDiamonds(p.price) : d.spendCoins(p.price);
            if (!ok) return (p.diamond ? "钻石不足" : "金币不足");
        }
        switch (p.kind) {
            case "skin":
                d.ownedSkins.add(p.id);
                break;
            case "frame":
                d.ownedFrames.add(p.id);
                break;
            case "theme":
                d.ownedThemes.add(p.id);
                break;
            case "avatar":
                d.ownedAvatars.add(p.id);
                break;
            default:
                break;
        }
        equip(d, p);
        d.save();
        return "已购买并装备 " + p.name;
    }

    public static void equip(PlayerData d, Product p) {
        switch (p.kind) {
            case "skin":
                d.skin = p.id;
                break;
            case "frame":
                d.frame = p.id;
                break;
            case "theme":
                d.theme = p.id;
                break;
            case "avatar":
                d.avatar = avatarEmoji(p.id);
                break;
            default:
                break;
        }
    }

    /** 返回购买结果文本（成功或失败原因）。 */
    public static String buyBundle(PlayerData d, Bundle b) {
        switch (b.id) {
            case "starter":
                if (d.packStarterBought) return "新手礼包已购买";
                if (!d.spendCoins(b.price)) return "金币不足";
                d.addCoins(500);
                d.addItem("slow", 1);
                d.packStarterBought = true;
                break;
            case "adv":
                if (d.packAdvBought) return "进阶礼包已购买";
                if (!d.spendCoins(b.price)) return "金币不足";
                d.addCoins(2000);
                d.ownedSkins.add("skin_neon");
                d.packAdvBought = true;
                break;
            case "luxury":
                if (PlayerData.weekKey().equals(d.packLuxuryWeek)) return "本周已购买豪华礼包";
                if (!d.spendCoins(b.price)) return "金币不足";
                d.addCoins(5000);
                d.addDiamonds(500);
                d.ownedSkins.add("skin_gold");
                d.packLuxuryWeek = PlayerData.weekKey();
                break;
            case "season":
                if (PlayerData.seasonKey().equals(d.packSeasonKey)) return "本赛季已购买赛季礼包";
                if (!d.spendDiamonds(b.price)) return "钻石不足";
                d.addCoins(3000);
                d.ownedFrames.add("frame_season");
                d.frame = "frame_season";
                d.packSeasonKey = PlayerData.seasonKey();
                break;
            default:
                break;
        }
        d.save();
        return "已购买 " + b.name;
    }

    public static boolean bundleAvailable(PlayerData d, Bundle b) {
        switch (b.id) {
            case "starter":
                return !d.packStarterBought;
            case "adv":
                return !d.packAdvBought;
            case "luxury":
                return !PlayerData.weekKey().equals(d.packLuxuryWeek);
            case "season":
                return !PlayerData.seasonKey().equals(d.packSeasonKey);
            default:
                return true;
        }
    }

    public static String buyItem(PlayerData d, ItemDef def, int count) {
        long total = def.price * count;
        boolean ok = def.diamond ? d.spendDiamonds(total) : d.spendCoins(total);
        if (!ok) return (def.diamond ? "钻石不足" : "金币不足");
        d.addItem(def.id, count);
        d.save();
        return "已购买 " + def.name + "×" + count;
    }

    public static String successRate(PlayerData d, boolean diamond) {
        return String.format(Locale.US, "当前余额：金币 %d / 钻石 %d", d.coins, d.diamonds);
    }
}
