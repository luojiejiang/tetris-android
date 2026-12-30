package com.luojiejiang.tetris;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.View;

/** 圆形头像：emoji + 头像框。 */
public class AvatarView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private String avatar = "🐱";
    private String frame = "frame_default";
    private Theme theme = Theme.of("theme_dark");

    public AvatarView(Context c) {
        super(c);
    }

    public AvatarView(Context c, AttributeSet a) {
        super(c, a);
    }

    public void setAvatar(String avatar, String frame, Theme theme) {
        if (avatar != null) this.avatar = avatar;
        if (frame != null) this.frame = frame;
        if (theme != null) this.theme = theme;
        invalidate();
    }

    public static int frameColor(String id) {
        switch (id) {
            case "frame_bronze":
                return 0xFFCD7F32;
            case "frame_silver":
                return 0xFFC0C8D0;
            case "frame_gold":
                return 0xFFFFD700;
            case "frame_diamond":
                return 0xFF57D7FF;
            case "frame_fire":
                return 0xFFFF5A1F;
            case "frame_starry":
                return 0xFF9B59FF;
            case "frame_weekly":
                return 0xFF1FA2D6;
            case "frame_season":
                return 0xFFFFD166;
            default:
                return 0xFF4A4A6A;
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth(), h = getHeight();
        float cx = w / 2f, cy = h / 2f;
        float r = Math.min(w, h) / 2f - 3f;
        float density = getResources().getDisplayMetrics().density;
        // 圆形背景
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(theme.surface);
        canvas.drawCircle(cx, cy, r, paint);
        // 头像框渐变环
        int fc = frameColor(frame);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Math.max(2f * density, r * 0.12f));
        paint.setColor(fc);
        canvas.drawCircle(cx, cy, r, paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Math.max(1f * density, r * 0.04f));
        paint.setColor(Color.argb(150, 255, 255, 255));
        canvas.drawArc(new RectF(cx - r, cy - r, cx + r, cy + r), -150, 80, false, paint);
        // emoji
        paint.setStyle(Paint.Style.FILL);
        paint.setTypeface(Typeface.DEFAULT);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTextSize(r * 1.05f);
        Paint.FontMetrics fm = paint.getFontMetrics();
        float baseline = cy - (fm.ascent + fm.descent) / 2f;
        canvas.drawText(avatar, cx, baseline, paint);
    }
}
