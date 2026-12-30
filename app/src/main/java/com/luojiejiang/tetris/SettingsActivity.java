package com.luojiejiang.tetris;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;

/** 设置界面：音频、操作、显示、存档。 */
public class SettingsActivity extends BaseActivity {
    private interface IntCallback {
        void onValue(int value);
    }

    private boolean building = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        initScrollPage();
        content.addView(topBar("设置"), matchWrap());
        building = true;

        content.addView(sectionTitle("音频"));
        addSlider("背景音乐音量", data.bgm, 0, 100, "%", new IntCallback() {
            @Override
            public void onValue(int v) {
                data.bgm = v;
                markChanged();
                AudioFx.get(SettingsActivity.this).reloadSettings();
                if (v > 0) AudioFx.get(SettingsActivity.this).startBgm();
                else AudioFx.get(SettingsActivity.this).stopBgm();
            }
        });
        addSlider("音效音量", data.sfx, 0, 100, "%", new IntCallback() {
            @Override
            public void onValue(int v) {
                data.sfx = v;
                markChanged();
                AudioFx.get(SettingsActivity.this).reloadSettings();
                if (v > 0) AudioFx.get(SettingsActivity.this).sfx(AudioFx.SFX_BUTTON);
            }
        });
        addSlider("震动强度", data.vibration, 0, 100, "%", new IntCallback() {
            @Override
            public void onValue(int v) {
                data.vibration = v;
                markChanged();
            }
        });
        addSwitch("语音播报", "消除和胜利时播放语音提示", data.voice, new SwitchCallback() {
            @Override
            public void onChecked(boolean checked) {
                data.voice = checked;
                markChanged();
            }
        });

        content.addView(sectionTitle("操作"));
        addSlider("触控灵敏度", data.sensitivity, 20, 100, "%", new IntCallback() {
            @Override
            public void onValue(int v) {
                data.sensitivity = v;
                markChanged();
            }
        });
        addSegmented("旋转方向", new String[]{"顺时针 ↻", "逆时针 ↺"}, data.rotateDir, new IntCallback() {
            @Override
            public void onValue(int v) {
                data.rotateDir = v;
                markChanged();
            }
        });
        addSegmented("按键大小", new String[]{"小", "中", "大"}, data.buttonSize, new IntCallback() {
            @Override
            public void onValue(int v) {
                data.buttonSize = v;
                markChanged();
            }
        });
        addSwitch("幽灵方块", "在落点位置显示半透明预览", data.ghost, new SwitchCallback() {
            @Override
            public void onChecked(boolean checked) {
                data.ghost = checked;
                markChanged();
            }
        });
        addSwitch("网格线", "显示棋盘网格", data.grid, new SwitchCallback() {
            @Override
            public void onChecked(boolean checked) {
                data.grid = checked;
                markChanged();
            }
        });
        addSwitch("双击硬降", "双击棋盘快速落底", data.doubleTap, new SwitchCallback() {
            @Override
            public void onChecked(boolean checked) {
                data.doubleTap = checked;
                markChanged();
            }
        });

        content.addView(sectionTitle("显示"));
        addSwitch("色盲模式", "使用高对比度配色，方块更易区分", data.colorblind, new SwitchCallback() {
            @Override
            public void onChecked(boolean checked) {
                data.colorblind = checked;
                markChanged();
            }
        });
        addSlider("屏幕亮度", data.brightness, 30, 100, "%", new IntCallback() {
            @Override
            public void onValue(int v) {
                data.brightness = v;
                markChanged();
                try {
                    WindowManager.LayoutParams lp = getWindow().getAttributes();
                    lp.screenBrightness = Math.max(0.3f, Math.min(1f, v / 100f));
                    getWindow().setAttributes(lp);
                } catch (Throwable ignored) {
                }
            }
        });
        addSegmented("屏幕方向", new String[]{"竖屏", "横屏", "自动"}, data.orientation, new IntCallback() {
            @Override
            public void onValue(int v) {
                data.orientation = v;
                markChanged();
                applyLook();
            }
        });
        addSegmented("字体大小", new String[]{"小", "中", "大"}, data.fontSize, new IntCallback() {
            @Override
            public void onValue(int v) {
                data.fontSize = v;
                markChanged();
                Ui.textScale = v == 0 ? 0.88f : (v == 2 ? 1.15f : 1f);
                recreate();
            }
        });

        content.addView(sectionTitle("存档与数据"));
        LinearLayout saveCard = (LinearLayout) card(content);
        TextView saveNote = Ui.text(this, "当前版本为离线版：设置、最高分、成就与聊天记录保存在本机；云存档为本地模拟。你可以导出存档文本备份，或粘贴文本导入。", theme.subtext, 12.5f, false);
        saveNote.setLineSpacing(pad(3), 1f);
        saveCard.addView(saveNote, matchWrap());
        android.widget.Button sync = Ui.button(this, "同步到云端（离线模拟）", theme.button, theme.buttonText, 13, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                data.save();
                ChatStore.get(SettingsActivity.this).open("");
                Ui.toast(SettingsActivity.this, "存档已写入本机；离线版无真实云端，可用导出备份");
            }
        });
        LinearLayout.LayoutParams sp = matchWrap();
        sp.setMargins(0, pad(10), 0, 0);
        saveCard.addView(sync, sp);
        LinearLayout row = Ui.row(this);
        android.widget.Button export = Ui.button(this, "导出存档", theme.grid, theme.text, 13, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Backup.showExport(SettingsActivity.this, data);
            }
        });
        android.widget.Button importBtn = Ui.button(this, "导入存档", theme.grid, theme.text, 13, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Backup.showImport(SettingsActivity.this, data);
            }
        });
        android.widget.Button clear = Ui.button(this, "清除数据", 0xFF8A2A2A, 0xFFFFFFFF, 13, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Backup.clear(SettingsActivity.this, data);
            }
        });
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        bp.setMargins(pad(3), pad(8), pad(3), 0);
        row.addView(export, bp);
        row.addView(importBtn, bp);
        LinearLayout.LayoutParams bp2 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        bp2.setMargins(pad(3), pad(8), pad(3), 0);
        row.addView(clear, bp2);
        saveCard.addView(row, matchWrap());

        LinearLayout about = (LinearLayout) card(content);
        TextView ver = Ui.text(this, "俄罗斯方块 · Android v1.0.0", theme.text, 13, true);
        about.addView(ver, matchWrap());
        TextView note = Ui.text(this, "根据《俄罗斯方块游戏需求文档》实现：经典/对战、聊天下拉、成就、商店、排行榜、礼包、道具与每日任务。", theme.subtext, 11.5f, false);
        note.setPadding(0, pad(6), 0, 0);
        note.setLineSpacing(pad(2), 1f);
        about.addView(note, matchWrap());

        building = false;
    }

    private void markChanged() {
        if (building) return;
        data.settingsChanged++;
        data.save();
    }

    private void addSlider(final String title, int initial, final int min, final int max, final String unit, final IntCallback cb) {
        LinearLayout box = (LinearLayout) card(content);
        LinearLayout top = Ui.row(this);
        top.setGravity(android.view.Gravity.CENTER_VERTICAL);
        top.addView(Ui.text(this, title, theme.text, 14, false), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        final TextView value = Ui.text(this, initial + unit, theme.accent, 14, true);
        top.addView(value);
        box.addView(top, matchWrap());

        SeekBar bar = new SeekBar(this);
        bar.setMax(max - min);
        bar.setProgress(Math.max(0, Math.min(max - min, initial - min)));
        try {
            bar.setProgressTintList(ColorStateList.valueOf(theme.accent));
            bar.setThumbTintList(ColorStateList.valueOf(theme.accent));
            bar.setProgressBackgroundTintList(ColorStateList.valueOf(theme.grid));
        } catch (Throwable ignored) {
        }
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int v = min + progress;
                value.setText(v + unit);
                if (fromUser) cb.onValue(v);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, pad(4), 0, 0);
        box.addView(bar, lp);
    }

    private interface SwitchCallback {
        void onChecked(boolean checked);
    }

    private void addSwitch(String title, String desc, boolean initial, final SwitchCallback cb) {
        LinearLayout box = (LinearLayout) card(content);
        LinearLayout top = Ui.row(this);
        top.setGravity(android.view.Gravity.CENTER_VERTICAL);
        LinearLayout texts = Ui.column(this);
        texts.addView(Ui.text(this, title, theme.text, 14, false));
        TextView d = Ui.text(this, desc, theme.subtext, 11.5f, false);
        d.setPadding(0, pad(3), 0, 0);
        texts.addView(d);
        top.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        Switch sw = new Switch(this);
        sw.setChecked(initial);
        sw.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(android.widget.CompoundButton buttonView, boolean isChecked) {
                if (!building) cb.onChecked(isChecked);
            }
        });
        top.addView(sw, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        box.addView(top, matchWrap());
    }

    private void addSegmented(String title, final String[] options, int selected, final IntCallback cb) {
        LinearLayout box = (LinearLayout) card(content);
        box.addView(Ui.text(this, title, theme.text, 14, false), matchWrap());
        LinearLayout row = Ui.row(this);
        row.setPadding(0, pad(8), 0, 0);
        final android.widget.Button[] btns = new android.widget.Button[options.length];
        for (int i = 0; i < options.length; i++) {
            final int idx = i;
            final android.widget.Button b = Ui.button(this, options[i], i == selected ? theme.accent : theme.grid,
                    i == selected ? 0xFFFFFFFF : theme.text, 13, null);
            b.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    AudioFx.get(SettingsActivity.this).sfx(AudioFx.SFX_BUTTON);
                    for (int j = 0; j < btns.length; j++) {
                        btns[j].setBackground(Ui.gradient(
                                Ui.lighten(j == idx ? theme.accent : theme.grid, 0.12f),
                                j == idx ? theme.accent : theme.grid, 12, SettingsActivity.this));
                        btns[j].setTextColor(j == idx ? 0xFFFFFFFF : theme.text);
                    }
                    if (!building) cb.onValue(idx);
                }
            });
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            p.setMargins(pad(3), 0, pad(3), 0);
            row.addView(b, p);
            btns[i] = b;
        }
        box.addView(row, matchWrap());
    }
}
