package com.luojiejiang.tetris;

import android.app.Activity;
import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.view.WindowManager;

/** 所有界面的基类：主题、字体缩放、屏幕方向、背景音乐与顶栏。 */
public abstract class BaseActivity extends Activity {
    protected PlayerData data;
    protected Theme theme;
    protected String boundTheme;
    protected LinearLayout content;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        data = new PlayerData(this);
        applyLook();
    }

    protected void applyLook() {
        theme = Theme.of(data.theme);
        boundTheme = data.theme;
        Ui.textScale = data.fontSize == 0 ? 0.88f : (data.fontSize == 2 ? 1.15f : 1f);
        int orient = data.orientation;
        if (orient == 0) setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        else if (orient == 1) setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
        else setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
        try {
            getWindow().setStatusBarColor(theme.bg);
            getWindow().setNavigationBarColor(theme.bg);
            WindowManager.LayoutParams lp = getWindow().getAttributes();
            lp.screenBrightness = Math.max(0.3f, Math.min(1f, data.brightness / 100f));
            getWindow().setAttributes(lp);
        } catch (Throwable ignored) {
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        data.load();
        data.resetDaily();
        if (!data.theme.equals(boundTheme)) {
            recreate();
            return;
        }
        Ui.textScale = data.fontSize == 0 ? 0.88f : (data.fontSize == 2 ? 1.15f : 1f);
        AudioFx.get(this).reloadSettings();
        AudioFx.get(this).startBgm();
    }

    @Override
    protected void onPause() {
        super.onPause();
        AudioFx.get(this).stopBgm();
    }

    /** 创建可滚动页面内容容器。 */
    protected void initScrollPage() {
        ScrollView sv = new ScrollView(this);
        sv.setFillViewport(true);
        sv.setBackgroundColor(theme.bg);
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(pad(16), pad(8), pad(16), pad(28));
        sv.addView(content, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        setContentView(sv);
    }

    /** 创建不可滚动页面容器。 */
    protected void initFixedPage() {
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setBackgroundColor(theme.bg);
        setContentView(content);
    }

    protected int pad(float dp) {
        return (int) Ui.dp(this, dp);
    }

    protected LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    protected LinearLayout.LayoutParams wrapWrap() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    protected View topBar(String title) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(pad(4), pad(6), pad(4), pad(6));
        TextView back = Ui.text(this, "‹", theme.text, 28, true);
        back.setPadding(pad(12), 0, pad(16), pad(6));
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AudioFx.get(BaseActivity.this).sfx(AudioFx.SFX_BUTTON);
                finish();
            }
        });
        row.addView(back);
        TextView t = Ui.text(this, title, theme.text, 19, true);
        row.addView(t, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        return row;
    }

    protected TextView sectionTitle(String title) {
        TextView t = Ui.text(this, title, theme.subtext, 12.5f, true);
        t.setPadding(0, pad(14), 0, pad(6));
        return t;
    }

    protected View card(LinearLayout parent) {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setBackground(Ui.round(theme.surface, 14, theme.grid, 1, this));
        c.setPadding(pad(14), pad(12), pad(14), pad(12));
        parent.addView(c, matchWrap());
        return c;
    }

    protected Button2 buttonBar(String text, Runnable onClick) {
        return new Button2(text, onClick);
    }

    /** 简易按钮描述符，避免重复引入 Button。 */
    protected class Button2 {
        public final String text;
        public final Runnable action;

        public Button2(String text, Runnable action) {
            this.text = text;
            this.action = action;
        }

        public android.widget.Button build() {
            android.widget.Button b = Ui.button(BaseActivity.this, text, theme.button, theme.buttonText, 13.5f, null);
            b.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    AudioFx.get(BaseActivity.this).sfx(AudioFx.SFX_BUTTON);
                    if (action != null) action.run();
                }
            });
            return b;
        }
    }
}
