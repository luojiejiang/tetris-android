package com.luojiejiang.tetris;

import android.os.Bundle;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;

/** 商店：皮肤、边框、主题、头像、礼包、道具与模拟充值。 */
public class ShopActivity extends BaseActivity {
    private static final String[] CATS = {"皮肤", "边框", "主题", "头像", "礼包", "道具", "充值"};

    private int currentCat = 0;
    private LinearLayout tabsHolder;
    private LinearLayout body;
    private TextView wallet;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (savedInstanceState != null) currentCat = savedInstanceState.getInt("shop_cat", 0);
        initScrollPage();
        content.addView(topBar("商店"), matchWrap());

        LinearLayout walletCard = (LinearLayout) card(content);
        wallet = Ui.text(this, "", theme.gold, 15, true);
        walletCard.addView(wallet, matchWrap());
        TextView hint = Ui.text(this, "离线演示版：金币/钻石购买与充值均为本地模拟，不产生真实扣费。", theme.subtext, 11.5f, false);
        hint.setPadding(0, pad(5), 0, 0);
        hint.setLineSpacing(pad(2), 1f);
        walletCard.addView(hint, matchWrap());

        tabsHolder = new LinearLayout(this);
        tabsHolder.setOrientation(LinearLayout.VERTICAL);
        content.addView(tabsHolder, matchWrap());

        body = Ui.column(this);
        content.addView(body, matchWrap());

        rebuildAll();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (wallet != null) rebuildAll();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt("shop_cat", currentCat);
    }

    private void rebuildAll() {
        refreshWallet();
        rebuildTabs();
        rebuildBody();
    }

    private void refreshWallet() {
        wallet.setText("💰 金币 " + data.coins + "      💎 钻石 " + data.diamonds);
    }

    private void rebuildTabs() {
        tabsHolder.removeAllViews();
        HorizontalScrollView hsv = new HorizontalScrollView(this);
        hsv.setHorizontalScrollBarEnabled(false);
        LinearLayout row = Ui.row(this);
        row.setPadding(0, pad(6), 0, pad(4));
        for (int i = 0; i < CATS.length; i++) {
            final int idx = i;
            boolean selected = i == currentCat;
            android.widget.Button b = Ui.button(this, CATS[i],
                    selected ? theme.accent : theme.grid,
                    selected ? 0xFFFFFFFF : theme.text, 12.5f, null);
            b.setBackground(selected
                    ? Ui.gradient(Ui.lighten(theme.accent, 0.12f), theme.accent, 14, this)
                    : Ui.gradient(Ui.lighten(theme.grid, 0.06f), theme.grid, 14, this));
            b.setPadding(pad(12), pad(7), pad(12), pad(7));
            b.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    AudioFx.get(ShopActivity.this).sfx(AudioFx.SFX_BUTTON);
                    currentCat = idx;
                    rebuildAll();
                }
            });
            LinearLayout.LayoutParams lp = wrapWrap();
            lp.setMargins(0, 0, pad(6), 0);
            row.addView(b, lp);
        }
        hsv.addView(row, new HorizontalScrollView.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        tabsHolder.addView(hsv, matchWrap());
    }

    private void rebuildBody() {
        body.removeAllViews();
        switch (currentCat) {
            case 0:
                addProductNote("方块皮肤：经典、霓虹、糖果、黄金、暗黑、像素、彩虹、水晶。");
                for (Shop.Product p : Shop.SKINS) addProduct(p);
                break;
            case 1:
                addProductNote("头像边框：青铜、白银、黄金、钻石、火焰、星空，赛季礼包还包含限定边框。");
                for (Shop.Product p : Shop.FRAMES) addProduct(p);
                break;
            case 2:
                addProductNote("主题背景：经典黑、星空蓝、森林绿、樱花粉、赛博朋克、海洋世界。");
                for (Shop.Product p : Shop.THEMES) addProduct(p);
                break;
            case 3:
                addProductNote("头像可使用基础动物表情；特殊表情头像通过商城获取。");
                for (Shop.Product p : Shop.AVATARS) addProduct(p);
                break;
            case 4:
                addProductNote("礼包按限购规则售卖，限购次数随时间自动重置。");
                for (Shop.Bundle b : Shop.BUNDLES) addBundle(b);
                break;
            case 5:
                addProductNote("道具用于对局中：减速器、清行炸弹、冻结器、双倍积分卡、护盾、干扰加倍器、时间延长器。");
                for (Shop.ItemDef d : Shop.ITEMS) addItem(d);
                break;
            case 6:
                addProductNote("充值档位（模拟）：1 元 = 10 钻石，部分档位额外赠送钻石。");
                for (Shop.Recharge r : Shop.RECHARGES) addRecharge(r);
                break;
            default:
                break;
        }
        body.addView(Ui.spacer(this, 10), matchWrap());
    }

    private void addProductNote(String text) {
        TextView t = Ui.text(this, text, theme.subtext, 12, false);
        t.setLineSpacing(pad(2), 1f);
        t.setPadding(pad(2), pad(6), pad(2), pad(8));
        body.addView(t, matchWrap());
    }

    private boolean isEquipped(Shop.Product p) {
        switch (p.kind) {
            case "skin":
                return p.id.equals(data.skin);
            case "frame":
                return p.id.equals(data.frame);
            case "theme":
                return p.id.equals(data.theme);
            case "avatar":
                return Shop.avatarEmoji(p.id).equals(data.avatar);
            default:
                return false;
        }
    }

    private View productPreview(final Shop.Product p) {
        if ("frame".equals(p.kind)) {
            AvatarView av = new AvatarView(this);
            av.setAvatar(data.avatar, p.id, theme);
            return av;
        }
        if ("avatar".equals(p.kind)) {
            TextView tv = Ui.text(this, Shop.avatarEmoji(p.id), theme.text, 30, false);
            tv.setGravity(Gravity.CENTER);
            tv.setBackground(Ui.round(theme.grid, 14, this));
            return tv;
        }
        if ("theme".equals(p.kind)) {
            return new View(this) {
                @Override
                protected void onDraw(Canvas canvas) {
                    Theme t = Theme.of(p.id);
                    float w = getWidth(), h = getHeight();
                    Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
                    paint.setColor(t.bg);
                    canvas.drawRoundRect(new RectF(0, 0, w, h), w * 0.22f, w * 0.22f, paint);
                    paint.setColor(t.board);
                    canvas.drawRoundRect(new RectF(w * 0.16f, h * 0.20f, w * 0.84f, h * 0.84f), w * 0.08f, w * 0.08f, paint);
                    paint.setColor(t.accent);
                    canvas.drawRect(w * 0.25f, h * 0.38f, w * 0.46f, h * 0.66f, paint);
                    paint.setColor(t.accent2);
                    canvas.drawRect(w * 0.54f, h * 0.38f, w * 0.75f, h * 0.66f, paint);
                    paint.setColor(t.gold);
                    canvas.drawCircle(w * 0.5f, h * 0.18f, w * 0.06f, paint);
                }
            };
        }
        // 方块皮肤：2×2 色块预览
        return new View(this) {
            @Override
            protected void onDraw(Canvas canvas) {
                float w = getWidth(), h = getHeight();
                Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
                paint.setColor(theme.surface);
                canvas.drawRoundRect(new RectF(0, 0, w, h), w * 0.22f, w * 0.22f, paint);
                float cell = Math.min(w, h) * 0.34f;
                float ox = (w - cell * 2f) / 2f;
                float oy = (h - cell * 2f) / 2f;
                float r = "skin_pixel".equals(p.id) ? 0f : cell * 0.16f;
                for (int i = 0; i < 4; i++) {
                    int type = i + 1;
                    paint.setColor(Theme.pieceColor(p.id, false, type));
                    float l = ox + (i % 2) * cell + 1.5f;
                    float t = oy + (i / 2) * cell + 1.5f;
                    canvas.drawRoundRect(new RectF(l, t, l + cell - 3f, t + cell - 3f), r, r, paint);
                }
            }
        };
    }

    private void addProduct(final Shop.Product p) {
        boolean owned = Shop.isOwned(data, p);
        boolean equipped = isEquipped(p);
        String action = equipped ? "使用中" : (owned ? "使用" : "购买");
        String price = owned ? "已拥有 · " : p.priceText() + " · ";

        LinearLayout c = (LinearLayout) card(body);
        LinearLayout top = Ui.row(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        View preview = productPreview(p);
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(pad(56), pad(56));
        plp.setMargins(0, 0, pad(10), 0);
        top.addView(preview, plp);
        top.addView(Ui.text(this, p.name, theme.text, 15, true), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        top.addView(Ui.badge(this, p.rarity, theme.accent2));
        c.addView(top, matchWrap());

        TextView desc = Ui.text(this, price + p.desc, theme.subtext, 12, false);
        desc.setPadding(0, pad(5), 0, pad(8));
        desc.setLineSpacing(pad(2), 1f);
        c.addView(desc, matchWrap());

        final android.widget.Button btn = Ui.button(this, action, equipped ? theme.grid : theme.button,
                equipped ? theme.subtext : theme.buttonText, 13, out -> {
                    String msg = Shop.buyOrEquip(data, p);
                    Ui.toast(ShopActivity.this, msg);
                    if (!msg.contains("不足")) {
                        AudioFx.get(ShopActivity.this).sfx(AudioFx.SFX_BUTTON);
                        if ("theme".equals(p.kind)) {
                            recreate();
                            return;
                        }
                        rebuildAll();
                    }
                });
        btn.setEnabled(!equipped);
        if (equipped) btn.setAlpha(0.65f);
        c.addView(btn, matchWrap());
    }

    private void addBundle(final Shop.Bundle b) {
        LinearLayout c = (LinearLayout) card(body);
        LinearLayout top = Ui.row(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.addView(Ui.text(this, b.name, theme.text, 15, true), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        top.addView(Ui.badge(this, b.limit, theme.gold));
        c.addView(top, matchWrap());

        TextView content = Ui.text(this, b.content + "\n" + b.origin + " · " + b.desc, theme.subtext, 12, false);
        content.setLineSpacing(pad(3), 1f);
        content.setPadding(0, pad(6), 0, pad(8));
        c.addView(content, matchWrap());

        final boolean available = Shop.bundleAvailable(data, b);
        android.widget.Button btn = Ui.button(this, available ? "购买 · " + b.priceText() : "限购中，暂不可购买",
                available ? theme.button : theme.grid, available ? theme.buttonText : theme.subtext, 13, null);
        btn.setEnabled(available);
        btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Ui.confirm(ShopActivity.this, "购买" + b.name,
                        "确定花费 " + b.priceText() + " 购买「" + b.name + "」吗？\n" + b.content,
                        new android.content.DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(android.content.DialogInterface dialog, int which) {
                                String msg = Shop.buyBundle(data, b);
                                Ui.toast(ShopActivity.this, msg);
                                if (msg.startsWith("已购买")) AudioFx.get(ShopActivity.this).sfx(AudioFx.SFX_BUTTON);
                                rebuildAll();
                            }
                        });
            }
        });
        c.addView(btn, matchWrap());
    }

    private void addItem(final Shop.ItemDef def) {
        LinearLayout c = (LinearLayout) card(body);
        LinearLayout top = Ui.row(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.addView(Ui.text(this, def.name, theme.text, 15, true), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        top.addView(Ui.badge(this, "持有 " + data.getItem(def.id), theme.accent2));
        c.addView(top, matchWrap());

        TextView desc = Ui.text(this, def.desc + "\n价格：" + def.priceText(), theme.subtext, 12, false);
        desc.setLineSpacing(pad(3), 1f);
        desc.setPadding(0, pad(6), 0, pad(8));
        c.addView(desc, matchWrap());

        android.widget.Button btn = Ui.button(this, "购买 1 个", theme.button, theme.buttonText, 13, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String msg = Shop.buyItem(data, def, 1);
                Ui.toast(ShopActivity.this, msg);
                if (!msg.contains("不足")) AudioFx.get(ShopActivity.this).sfx(AudioFx.SFX_BUTTON);
                rebuildAll();
            }
        });
        c.addView(btn, matchWrap());
    }

    private void addRecharge(final Shop.Recharge r) {
        LinearLayout c = (LinearLayout) card(body);
        c.addView(Ui.text(this, r.title(), theme.gold, 15, true), matchWrap());
        TextView desc = Ui.text(this, "到账 " + r.diamonds + " 钻石" + (r.bonus > 0 ? "，额外赠送 " + r.bonus + " 钻石" : "，无额外赠送")
                + "。模拟支付，不产生真实扣费。", theme.subtext, 12, false);
        desc.setPadding(0, pad(6), 0, pad(8));
        desc.setLineSpacing(pad(2), 1f);
        c.addView(desc, matchWrap());
        android.widget.Button btn = Ui.button(this, "模拟支付 ¥" + r.priceYuan, theme.button, theme.buttonText, 13, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Ui.confirm(ShopActivity.this, "模拟充值", "模拟支付 ¥" + r.priceYuan + "，获得 "
                                + (r.diamonds + r.bonus) + " 钻石？", new android.content.DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(android.content.DialogInterface dialog, int which) {
                        data.addDiamonds(r.diamonds + r.bonus);
                        data.save();
                        AudioFx.get(ShopActivity.this).sfx(AudioFx.SFX_WIN);
                        Ui.toast(ShopActivity.this, "充值成功（模拟）：+" + (r.diamonds + r.bonus) + " 钻石");
                        rebuildAll();
                    }
                });
            }
        });
        c.addView(btn, matchWrap());
    }
}
