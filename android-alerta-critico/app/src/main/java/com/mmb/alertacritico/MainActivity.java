package com.mmb.alertacritico;

import android.app.Activity;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private LinearLayout root;
    private TextView status;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        ScrollView scroll = new ScrollView(this);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(20), dp(20), dp(20));
        root.setBackgroundColor(Color.rgb(245, 247, 250));
        scroll.addView(root);
        setContentView(scroll);

        addText("MMB ALERTA CRÍTICO", 28, true);
        addText("BUILD DIAGNÓSTICA 2.0", 14, false);
        status = addText("Se você está vendo esta tela, o APK abriu corretamente.", 18, true);
        addButton("TESTAR ACIDENTE", 1);
        addButton("TESTAR TROCA PRÓXIMA", 2);
        addButton("TESTAR TURNO EXCEDIDO", 3);
        addButton("TESTE AUTOMÁTICO 5s / 15s / 25s", 4);
        addButton("CONFIGURAR NÃO PERTURBE", 5);
        addButton("PARAR SOM", 6);
        addText("Esta build usa apenas APIs Android básicas, sem WebView, Google Play Services, AndroidX ou bibliotecas externas.", 13, false);
    }

    private TextView addText(String text, int sp, boolean bold) {
        TextView v = new TextView(this);
        v.setText(text);
        v.setTextSize(sp);
        v.setTextColor(Color.rgb(16, 24, 40));
        v.setPadding(0, dp(10), 0, dp(10));
        if (bold) v.setTypeface(null, android.graphics.Typeface.BOLD);
        root.addView(v);
        return v;
    }

    private void addButton(String label, final int action) {
        Button b = new Button(this);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextSize(16);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(8);
        root.addView(b, lp);
        b.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { onAction(action); }
        });
    }

    private void onAction(int action) {
        if (action >= 1 && action <= 3) {
            AlarmReceiver.play(this, action);
            status.setText("Alerta em execução: " + labelFor(action));
            return;
        }
        if (action == 4) {
            schedule(1, 5000, 101);
            schedule(2, 15000, 102);
            schedule(3, 25000, 103);
            status.setText("Teste automático agendado. Pode bloquear a tela.");
            return;
        }
        if (action == 5) {
            try {
                startActivity(new Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS));
            } catch (Exception e) {
                Toast.makeText(this, "Não foi possível abrir a configuração de Não Perturbe.", Toast.LENGTH_LONG).show();
            }
            return;
        }
        if (action == 6) {
            AlarmReceiver.stop(this);
            status.setText("Som parado.");
        }
    }

    private String labelFor(int type) {
        if (type == 1) return "ACIDENTE";
        if (type == 2) return "TROCA PRÓXIMA";
        return "TURNO EXCEDIDO";
    }

    private void schedule(int type, long delay, int requestCode) {
        Intent i = new Intent(this, AlarmReceiver.class);
        i.putExtra("type", type);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= 23) flags |= PendingIntent.FLAG_IMMUTABLE;
        PendingIntent pi = PendingIntent.getBroadcast(this, requestCode, i, flags);
        AlarmManager am = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        long when = System.currentTimeMillis() + delay;
        if (am == null) return;
        if (Build.VERSION.SDK_INT >= 23) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, when, pi);
        else if (Build.VERSION.SDK_INT >= 19) am.setExact(AlarmManager.RTC_WAKEUP, when, pi);
        else am.set(AlarmManager.RTC_WAKEUP, when, pi);
    }

    private int dp(int n) {
        return (int) (n * getResources().getDisplayMetrics().density + 0.5f);
    }
}
