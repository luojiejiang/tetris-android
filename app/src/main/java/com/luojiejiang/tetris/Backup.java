package com.luojiejiang.tetris;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.text.InputType;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;

/** 存档导出/导入/清除。 */
public class Backup {
    public static String exportToClipboard(Context c, PlayerData d) {
        String json = d.exportJson();
        try {
            ClipboardManager cm = (ClipboardManager) c.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("tetris_save", json));
        } catch (Throwable ignored) {
        }
        return json;
    }

    public static void shareExport(Activity a, PlayerData d) {
        String json = exportToClipboard(a, d);
        Intent it = new Intent(Intent.ACTION_SEND);
        it.setType("text/plain");
        it.putExtra(Intent.EXTRA_SUBJECT, "俄罗斯方块存档");
        it.putExtra(Intent.EXTRA_TEXT, json);
        try {
            a.startActivity(Intent.createChooser(it, "分享存档"));
        } catch (Throwable e) {
            Ui.toast(a, "无法调起分享，存档已复制到剪贴板");
        }
    }

    public static void showArchiveDialog(Activity a, PlayerData d, Theme theme) {
        String[] items = {"导出存档（复制到剪贴板 / 分享）", "导入存档", "清除本地数据"};
        new AlertDialog.Builder(a, android.R.style.Theme_Material_Light_Dialog_Alert)
                .setTitle("存档管理")
                .setItems(items, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        if (which == 0) showExport(a, d);
                        else if (which == 1) showImport(a, d);
                        else clear(a, d);
                    }
                })
                .setNegativeButton("关闭", null)
                .show();
    }

    public static void showExport(Activity a, PlayerData d) {
        exportToClipboard(a, d);
        new AlertDialog.Builder(a, android.R.style.Theme_Material_Light_Dialog_Alert)
                .setTitle("导出存档")
                .setMessage("存档 JSON 已复制到剪贴板。\n可粘贴保存到任意位置，或在其他设备导入恢复。\n\n（离线版本不支持云存档同步）")
                .setPositiveButton("分享", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        shareExport(a, d);
                    }
                })
                .setNegativeButton("确定", null)
                .show();
    }

    public static void showImport(Activity a, PlayerData d) {
        final EditText et = new EditText(a);
        et.setHint("在此粘贴存档 JSON");
        et.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        et.setTextColor(0xFF222222);
        et.setHintTextColor(0xFF999999);
        et.setMinLines(5);
        et.setMaxLines(10);
        int pad = (int) Ui.dp(a, 16);
        LinearLayout box = new LinearLayout(a);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(pad, pad / 2, pad, 0);
        box.addView(et, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        new AlertDialog.Builder(a, android.R.style.Theme_Material_Light_Dialog_Alert)
                .setTitle("导入存档")
                .setView(box)
                .setNegativeButton("取消", null)
                .setPositiveButton("导入", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        boolean ok = d.importJson(et.getText().toString().trim());
                        if (ok) {
                            Ui.toast(a, "导入成功");
                            AudioFx.get(a).reloadSettings();
                            a.recreate();
                        } else {
                            Ui.toast(a, "存档格式无效，导入失败");
                        }
                    }
                })
                .show();
    }

    public static void clear(Activity a, PlayerData d) {
        new AlertDialog.Builder(a, android.R.style.Theme_Material_Light_Dialog_Alert)
                .setTitle("清除本地数据")
                .setMessage("此操作会删除所有本地进度、货币、道具、成就与设置，且无法恢复。确定继续吗？")
                .setNegativeButton("取消", null)
                .setPositiveButton("清除", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        a.getApplicationContext().getSharedPreferences(PlayerData.PREFS, Context.MODE_PRIVATE).edit().clear().apply();
                        ChatStore.get(a).resetAll();
                        AudioFx.get(a).reloadSettings();
                        Ui.toast(a, "本地数据已清除");
                        a.recreate();
                    }
                })
                .show();
    }
}
