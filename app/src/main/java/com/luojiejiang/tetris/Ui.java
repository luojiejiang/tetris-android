package com.luojiejiang.tetris;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

/** 通用 UI 小工具，全部用代码构建界面，避免引入 XML 布局与额外依赖。 */
public final class Ui {
    /** 全局字体缩放（由设置中的字体大小控制） */
    public static float textScale = 1f;

    private Ui() {
    }

    public static float dp(Context c, float v) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, c.getResources().getDisplayMetrics());
    }

    public static float sp(Context c, float v) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, v, c.getResources().getDisplayMetrics());
    }

    public static GradientDrawable round(int color, float radiusDp, Context c) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.RECTANGLE);
        g.setColor(color);
        g.setCornerRadius(dp(c, radiusDp));
        return g;
    }

    public static GradientDrawable round(int color, float radiusDp, int strokeColor, float strokeDp, Context c) {
        GradientDrawable g = round(color, radiusDp, c);
        g.setStroke(Math.max(1, (int) dp(c, strokeDp)), strokeColor);
        return g;
    }

    public static GradientDrawable gradient(int start, int end, float radiusDp, Context c) {
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{start, end});
        g.setCornerRadius(dp(c, radiusDp));
        g.setShape(GradientDrawable.RECTANGLE);
        return g;
    }

    public static TextView text(Context c, String s, int color, float sizeSp, boolean bold) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextColor(color);
        t.setTextSize(sizeSp * textScale);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setIncludeFontPadding(false);
        return t;
    }

    public static Button button(Context c, String s, int bgColor, int textColor, float sizeSp, View.OnClickListener l) {
        Button b = new Button(c);
        b.setAllCaps(false);
        b.setText(s);
        b.setTextColor(textColor);
        b.setTextSize(sizeSp * textScale);
        b.setBackground(gradient(lighten(bgColor, 0.12f), bgColor, 12, c));
        b.setPadding((int) dp(c, 10), (int) dp(c, 6), (int) dp(c, 10), (int) dp(c, 6));
        b.setMinHeight(0);
        b.setMinimumHeight(0);
        b.setMinWidth(0);
        b.setMinimumWidth(0);
        b.setStateListAnimator(null);
        b.setOnClickListener(l);
        return b;
    }

    public static LinearLayout column(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    public static LinearLayout row(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.HORIZONTAL);
        return l;
    }

    public static LinearLayout.LayoutParams lp(int w, int h) {
        return new LinearLayout.LayoutParams(w, h);
    }

    public static LinearLayout.LayoutParams lpWeight(float weight) {
        return new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, weight);
    }

    public static LinearLayout.LayoutParams lpMatch() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    public static LinearLayout.LayoutParams lpWrap() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    public static View margin(View v, float l, float t, float r, float b, Context c) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        p.setMargins((int) dp(c, l), (int) dp(c, t), (int) dp(c, r), (int) dp(c, b));
        v.setLayoutParams(p);
        return v;
    }

    public static View spacer(Context c, float h) {
        View v = new View(c);
        v.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, (int) dp(c, h)));
        return v;
    }

    public static void toast(Context c, String s) {
        Toast.makeText(c, s, Toast.LENGTH_SHORT).show();
    }

    public static AlertDialog alert(Context c, String title, String msg) {
        return new AlertDialog.Builder(c, android.R.style.Theme_Material_Light_Dialog_Alert)
                .setTitle(title)
                .setMessage(msg)
                .setPositiveButton("确定", null)
                .show();
    }

    public static AlertDialog confirm(Context c, String title, String msg, DialogInterface.OnClickListener onOk) {
        return new AlertDialog.Builder(c, android.R.style.Theme_Material_Light_Dialog_Alert)
                .setTitle(title)
                .setMessage(msg)
                .setNegativeButton("取消", null)
                .setPositiveButton("确定", onOk)
                .show();
    }

    public interface InputCallback {
        void onInput(String value);
    }

    public static AlertDialog prompt(Context c, String title, String hint, String initial, boolean numeric, InputCallback cb) {
        final EditText et = new EditText(c);
        et.setHint(hint);
        et.setText(initial == null ? "" : initial);
        et.setTextColor(0xFF222222);
        et.setHintTextColor(0xFF999999);
        et.setSingleLine(true);
        if (numeric) et.setInputType(InputType.TYPE_CLASS_NUMBER);
        int pad = (int) dp(c, 18);
        LinearLayout box = new LinearLayout(c);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(pad, pad / 2, pad, 0);
        box.addView(et, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return new AlertDialog.Builder(c, android.R.style.Theme_Material_Light_Dialog_Alert)
                .setTitle(title)
                .setView(box)
                .setNegativeButton("取消", null)
                .setPositiveButton("确定", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        if (cb != null) cb.onInput(et.getText().toString().trim());
                    }
                })
                .show();
    }

    /**
     * 长按连续触发（DAS/ARR）：按下立即执行一次，按住 initial 毫秒后每 interval 毫秒重复。
     */
    public static void autoRepeat(final View v, final Runnable action, final long initial, final long interval) {
        final Handler h = new Handler(Looper.getMainLooper());
        final Runnable[] rep = new Runnable[1];
        rep[0] = new Runnable() {
            @Override
            public void run() {
                action.run();
                h.postDelayed(this, interval);
            }
        };
        v.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent ev) {
                switch (ev.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        view.setPressed(true);
                        view.animate().scaleX(0.94f).scaleY(0.94f).setDuration(60).start();
                        action.run();
                        h.postDelayed(rep[0], Math.max(60, initial));
                        return true;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        view.setPressed(false);
                        view.animate().scaleX(1f).scaleY(1f).setDuration(80).start();
                        h.removeCallbacks(rep[0]);
                        return true;
                    default:
                        return false;
                }
            }
        });
    }

    public static int lighten(int color, float f) {
        int r = (color >> 16) & 0xFF, g = (color >> 8) & 0xFF, b = color & 0xFF;
        r = (int) (r + (255 - r) * f);
        g = (int) (g + (255 - g) * f);
        b = (int) (b + (255 - b) * f);
        return 0xFF000000 | (Math.min(255, r) << 16) | (Math.min(255, g) << 8) | Math.min(255, b);
    }

    public static int darken(int color, float f) {
        int r = (color >> 16) & 0xFF, g = (color >> 8) & 0xFF, b = color & 0xFF;
        r = (int) (r * (1 - f));
        g = (int) (g * (1 - f));
        b = (int) (b * (1 - f));
        return 0xFF000000 | (Math.max(0, r) << 16) | (Math.max(0, g) << 8) | Math.max(0, b);
    }

    public static LinearLayout.LayoutParams params(int w, int h, int marginDp, Context c) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(w, h);
        int m = (int) dp(c, marginDp);
        p.setMargins(m, m, m, m);
        return p;
    }

    public static View divider(Context c, int color) {
        View v = new View(c);
        v.setBackgroundColor(color);
        v.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, (int) dp(c, 0.6f))));
        return v;
    }

    public static TextView badge(Context c, String s, int color) {
        TextView t = text(c, s, 0xFFFFFFFF, 10, true);
        t.setBackground(round(color, 7, c));
        t.setPadding((int) dp(c, 5), (int) dp(c, 1), (int) dp(c, 5), (int) dp(c, 1));
        t.setGravity(Gravity.CENTER);
        return t;
    }

    public static View labelValue(Context c, String label, String value, int labelColor, int valueColor, float sp) {
        LinearLayout row = row(c);
        TextView l = text(c, label, labelColor, sp, false);
        TextView v = text(c, value, valueColor, sp, true);
        v.setGravity(Gravity.END);
        row.addView(l, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(v);
        return row;
    }
}
