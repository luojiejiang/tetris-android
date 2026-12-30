package com.luojiejiang.tetris;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioTrack;
import android.media.ToneGenerator;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;

/**
 * 用系统 ToneGenerator 播放音效、用 AudioTrack 合成并循环背景音乐；不依赖任何音频资源。
 */
public class AudioFx {
    public static final int SFX_MOVE = 0;
    public static final int SFX_ROTATE = 1;
    public static final int SFX_LOCK = 2;
    public static final int SFX_CLEAR = 3;
    public static final int SFX_TETRIS = 4;
    public static final int SFX_GAMEOVER = 5;
    public static final int SFX_WIN = 6;
    public static final int SFX_BUTTON = 7;

    private static final int SR = 22050;
    private static AudioFx instance;
    private final Context ctx;
    private final PlayerData data;
    private ToneGenerator tone;
    private AudioTrack bgm;
    private boolean bgmPlaying = false;
    private long lastClearTime = 0;
    private int clearCombo = 0;
    private Vibrator vibrator;

    private AudioFx(Context c) {
        ctx = c.getApplicationContext();
        data = new PlayerData(ctx);
        try {
            tone = new ToneGenerator(AudioManager.STREAM_MUSIC, 70);
        } catch (Throwable ignored) {
            tone = null;
        }
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                VibratorManager vm = (VibratorManager) ctx.getSystemService(Context.VIBRATOR_MANAGER_SERVICE);
                vibrator = vm != null ? vm.getDefaultVibrator() : null;
            } else {
                vibrator = (Vibrator) ctx.getSystemService(Context.VIBRATOR_SERVICE);
            }
        } catch (Throwable ignored) {
            vibrator = null;
        }
        buildBgm();
    }

    public static synchronized AudioFx get(Context c) {
        if (instance == null) instance = new AudioFx(c);
        return instance;
    }

    public void reloadSettings() {
        data.load();
        if (bgm != null) {
            try {
                bgm.setVolume(data.bgm / 100f);
            } catch (Throwable ignored) {
            }
        }
        if (tone == null) {
            try {
                tone = new ToneGenerator(AudioManager.STREAM_MUSIC, 70);
            } catch (Throwable ignored) {
            }
        }
    }

    private void buildBgm() {
        try {
            // 16 拍、140 BPM 的简单 8-bit 循环旋律
            int beat = (int) (SR * 60.0 / 140.0);
            int[] melody = {523, 659, 784, 659, 523, 587, 659, 587, 440, 523, 659, 523, 392, 440, 523, 440};
            int total = beat * melody.length;
            short[] pcm = new short[total];
            for (int b = 0; b < melody.length; b++) {
                int freq = melody[b];
                for (int i = 0; i < beat; i++) {
                    int idx = b * beat + i;
                    double env = i < 400 ? i / 400.0 : Math.max(0, 1 - (i - 400) / (double) (beat - 400));
                    double sq = (Math.sin(2 * Math.PI * freq * idx / SR) >= 0) ? 1 : -1;
                    double bass = (Math.sin(2 * Math.PI * (freq / 4.0) * idx / SR) >= 0) ? 0.35 : -0.35;
                    double v = (sq * 0.18 + bass) * env;
                    pcm[idx] = (short) (v * Short.MAX_VALUE);
                }
            }
            int minBuf = AudioTrack.getMinBufferSize(SR, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT);
            bgm = new AudioTrack.Builder()
                    .setAudioAttributes(new AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build())
                    .setAudioFormat(new AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(SR)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build())
                    .setBufferSizeInBytes(Math.max(minBuf, pcm.length * 2))
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build();
            bgm.write(pcm, 0, pcm.length);
            bgm.setLoopPoints(0, pcm.length, -1);
            bgm.setVolume(data.bgm / 100f);
        } catch (Throwable ignored) {
            bgm = null;
        }
    }

    public void startBgm() {
        data.load();
        if (bgm == null || data.bgm <= 0) return;
        try {
            if (bgm.getPlayState() != AudioTrack.PLAYSTATE_PLAYING) {
                bgm.setVolume(data.bgm / 100f);
                bgm.play();
                bgmPlaying = true;
            }
        } catch (Throwable ignored) {
        }
    }

    public void stopBgm() {
        if (bgm == null) return;
        try {
            if (bgm.getPlayState() == AudioTrack.PLAYSTATE_PLAYING) {
                bgm.pause();
            }
            bgmPlaying = false;
        } catch (Throwable ignored) {
        }
    }

    public void sfx(int which) {
        if (tone == null || data.sfx <= 0) return;
        int dur = 35;
        int t = ToneGenerator.TONE_PROP_BEEP;
        switch (which) {
            case SFX_MOVE:
                t = ToneGenerator.TONE_PROP_BEEP;
                dur = 22;
                break;
            case SFX_ROTATE:
                t = ToneGenerator.TONE_PROP_BEEP2;
                dur = 28;
                break;
            case SFX_LOCK:
                t = ToneGenerator.TONE_PROP_ACK;
                dur = 34;
                break;
            case SFX_CLEAR:
                t = ToneGenerator.TONE_PROP_ACK;
                dur = 90;
                break;
            case SFX_TETRIS:
                t = ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD;
                dur = 140;
                break;
            case SFX_GAMEOVER:
                t = ToneGenerator.TONE_PROP_NACK;
                dur = 260;
                break;
            case SFX_WIN:
                t = ToneGenerator.TONE_CDMA_ONE_MIN_BEEP;
                dur = 180;
                break;
            case SFX_BUTTON:
                t = ToneGenerator.TONE_PROP_BEEP;
                dur = 18;
                break;
            default:
                break;
        }
        try {
            tone.startTone(t, dur);
        } catch (Throwable ignored) {
        }
    }

    public void lineClear(int count) {
        long now = System.currentTimeMillis();
        if (now - lastClearTime < 3000) clearCombo++;
        else clearCombo = 0;
        lastClearTime = now;
        sfx(count >= 4 ? SFX_TETRIS : SFX_CLEAR);
    }

    public void vibrate(int ms) {
        if (vibrator == null || data.vibration <= 0) return;
        int amp = Math.min(255, (int) (data.vibration * 2.55));
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(ms, amp));
            } else {
                vibrator.vibrate(ms);
            }
        } catch (Throwable ignored) {
        }
    }
}
