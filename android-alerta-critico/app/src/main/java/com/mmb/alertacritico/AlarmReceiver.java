package com.mmb.alertacritico;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.widget.Toast;

public class AlarmReceiver extends BroadcastReceiver {
    private static ToneGenerator tone;
    private static Vibrator vibrator;
    private static int oldAlarmVolume = -1;

    @Override
    public void onReceive(Context context, Intent intent) {
        play(context, intent.getIntExtra("type", 1));
    }

    public static synchronized void play(Context context, int type) {
        stop(context);

        AudioManager am = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
        if (am != null) {
            oldAlarmVolume = am.getStreamVolume(AudioManager.STREAM_ALARM);
            int max = am.getStreamMaxVolume(AudioManager.STREAM_ALARM);
            try { am.setStreamVolume(AudioManager.STREAM_ALARM, max, 0); } catch (Exception ignored) {}
        }

        tone = new ToneGenerator(AudioManager.STREAM_ALARM, 100);
        int toneType;
        if (type == 1) toneType = ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD;
        else if (type == 2) toneType = ToneGenerator.TONE_PROP_BEEP2;
        else toneType = ToneGenerator.TONE_CDMA_EMERGENCY_RINGBACK;
        tone.startTone(toneType, 30000);

        vibrator = (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
        if (vibrator != null) {
            long[] pattern = new long[]{0, 700, 350, 700, 350, 1400};
            try {
                if (Build.VERSION.SDK_INT >= 26) vibrator.vibrate(VibrationEffect.createWaveform(pattern, 0));
                else vibrator.vibrate(pattern, 0);
            } catch (Exception ignored) {}
        }

        String msg = type == 1 ? "ACIDENTE" : (type == 2 ? "TROCA PRÓXIMA" : "TURNO EXCEDIDO");
        Toast.makeText(context, "MMB ALERTA: " + msg, Toast.LENGTH_LONG).show();
    }

    public static synchronized void stop(Context context) {
        if (tone != null) {
            try { tone.stopTone(); tone.release(); } catch (Exception ignored) {}
            tone = null;
        }
        if (vibrator != null) {
            try { vibrator.cancel(); } catch (Exception ignored) {}
            vibrator = null;
        }
        if (oldAlarmVolume >= 0) {
            AudioManager am = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
            if (am != null) {
                try { am.setStreamVolume(AudioManager.STREAM_ALARM, oldAlarmVolume, 0); } catch (Exception ignored) {}
            }
            oldAlarmVolume = -1;
        }
    }
}
