package com.app.fraudguard;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

public class FraudForegroundService extends Service {

    // Channel ID'ler
    private static final String FG_CHANNEL_ID = "fraud_guard_fg";
    private static final String MEDIUM_CHANNEL_ID = "fraud_guard_medium";
    private static final String HIGH_CHANNEL_ID = "fraud_guard_high";
    private static final String CRITICAL_CHANNEL_ID = "fraud_guard_critical";

    private static final int FG_ID = 1;
    private static final int ALERT_ID = 100;

    @Override
    public void onCreate() {
        super.onCreate();
        createChannels();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {

        //Foreground servis bildirimi (her zaman)
        Notification fg =
                new NotificationCompat.Builder(this, FG_CHANNEL_ID)
                        .setContentTitle("FraudGuard Aktif")
                        .setContentText("Dolandırıcılık koruması çalışıyor")
                        .setSmallIcon(android.R.drawable.ic_dialog_info)
                        .setOngoing(true)
                        .build();

        startForeground(FG_ID, fg);

        //Risk uyarısı
        if (intent != null && intent.hasExtra("risk_score")) {
            int score = intent.getIntExtra("risk_score", 0);
            String reasons = intent.getStringExtra("risk_reasons");

            sendRiskAlert(score, reasons);
        }

        return START_STICKY;
    }

    private void sendRiskAlert(int score, String reasons) {

        if (reasons == null) reasons = "Belirtilmedi";

        String channelId;
        String title;
        boolean vibrate = false;
        boolean sound = false;

        if (score >= 90) {
            channelId = CRITICAL_CHANNEL_ID;
            title = "🚨 ACİL – Yüksek Dolandırıcılık Riski";
            vibrate = true;
            sound = true;
        } else if (score >= 70) {
            channelId = HIGH_CHANNEL_ID;
            title = "🔴 Yüksek Dolandırıcılık Riski";
            vibrate = true;
        } else {
            channelId = MEDIUM_CHANNEL_ID;
            title = "🟡 Olası Dolandırıcılık Riski";
        }

        String recommendation =
                "\n\nÖneri:\n" +
                        "• Linke tıklamayın\n" +
                        "• Göndereni arayarak doğrulayın\n" +
                        "• Kişisel bilgi paylaşmayın";

        String message =
                "Risk Skoru: " + score + "\n\n" +
                        "Tespit Edilenler:\n" +
                        reasons +
                        recommendation;

        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(this, channelId)
                        .setContentTitle(title)
                        .setStyle(new NotificationCompat.BigTextStyle()
                                .bigText(message))
                        .setSmallIcon(android.R.drawable.stat_sys_warning)
                        .setAutoCancel(true);

        if (vibrate) {
            builder.setVibrate(new long[]{0, 500, 250, 500});
        }

        if (sound) {
            builder.setDefaults(NotificationCompat.DEFAULT_SOUND);
        }

        NotificationManager manager =
                (NotificationManager) getSystemService(NOTIFICATION_SERVICE);

        manager.notify(ALERT_ID, builder.build());
    }


    private void createChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            NotificationManager nm =
                    getSystemService(NotificationManager.class);

            NotificationChannel fg =
                    new NotificationChannel(
                            FG_CHANNEL_ID,
                            "FraudGuard Çalışıyor",
                            NotificationManager.IMPORTANCE_HIGH
                    );
            fg.enableVibration(false);

            NotificationChannel medium =
                    new NotificationChannel(
                            MEDIUM_CHANNEL_ID,
                            "FraudGuard – Orta Risk",
                            NotificationManager.IMPORTANCE_DEFAULT
                    );

            NotificationChannel high =
                    new NotificationChannel(
                            HIGH_CHANNEL_ID,
                            "FraudGuard – Yüksek Risk",
                            NotificationManager.IMPORTANCE_HIGH
                    );
            high.enableVibration(true);

            NotificationChannel critical =
                    new NotificationChannel(
                            CRITICAL_CHANNEL_ID,
                            "FraudGuard – Kritik Risk",
                            NotificationManager.IMPORTANCE_HIGH
                    );
            critical.enableVibration(true);
            critical.enableLights(true);

            nm.createNotificationChannel(fg);
            nm.createNotificationChannel(medium);
            nm.createNotificationChannel(high);
            nm.createNotificationChannel(critical);
        }
    }


    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
