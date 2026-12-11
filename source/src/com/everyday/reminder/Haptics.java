package com.everyday.reminder;

import android.content.Context;
import android.media.AudioAttributes;
import android.os.Build;
import android.os.VibrationAttributes;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;

final class Haptics {
    private static final long PULSE_MS = 50;
    private static final int SDK_VIBRATION_ATTRIBUTES = 33;
    private static final int SDK_VIBRATOR_MANAGER = 31;
    private static final int SDK_AUDIO_ATTRIBUTES = 26;
    private static final int USAGE_TOUCH = 18;
    private static final int USAGE_NOTIFICATION = 13;
    private static final int ANY_AMPLITUDE = -1;

    private Haptics() {
    }

    static void pulse(Context context) {
        Vibrator vibrator = defaultVibrator(context.getApplicationContext());
        if (vibrator != null && vibrator.hasVibrator()) {
            vibrateOnce(vibrator);
        }
    }

    private static void vibrateOnce(Vibrator vibrator) {
        VibrationEffect effect = VibrationEffect.createOneShot(PULSE_MS, ANY_AMPLITUDE);
        if (Build.VERSION.SDK_INT >= SDK_VIBRATION_ATTRIBUTES) {
            vibrator.vibrate(effect, new VibrationAttributes.Builder().setUsage(USAGE_TOUCH).build());
        } else if (Build.VERSION.SDK_INT >= SDK_AUDIO_ATTRIBUTES) {
            vibrator.vibrate(effect, new AudioAttributes.Builder().setUsage(USAGE_NOTIFICATION).build());
        } else {
            vibrator.vibrate(PULSE_MS);
        }
    }

    private static Vibrator defaultVibrator(Context context) {
        if (Build.VERSION.SDK_INT >= SDK_VIBRATOR_MANAGER) {
            VibratorManager vibratorManager = (VibratorManager) context.getSystemService("vibrator_manager");
            if (vibratorManager != null) {
                return vibratorManager.getDefaultVibrator();
            }
            return null;
        }
        return (Vibrator) context.getSystemService("vibrator");
    }
}
