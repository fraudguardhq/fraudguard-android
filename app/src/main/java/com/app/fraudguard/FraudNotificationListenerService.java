package com.app.fraudguard;

import android.content.Intent;
import android.os.Build;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import android.util.Log;

import com.google.gson.Gson;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.TimeUnit;

import okhttp3.*;

public class FraudNotificationListenerService extends NotificationListenerService {

    private static final String TAG = "FraudNLS";

    private static final String BACKEND_URL =
            "http://<IP_ADDRESS>/analyze";

    private final OkHttpClient client =
            new OkHttpClient.Builder()
                    .connectTimeout(5, TimeUnit.SECONDS)
                    .readTimeout(5, TimeUnit.SECONDS)
                    .build();

    private final Gson gson = new Gson();

    // Duplicate önleme için son mesaj cache
    private String lastProcessedText = "";

    @Override
    public void onNotificationPosted(StatusBarNotification sbn) {

        if (sbn == null ||
                sbn.getNotification() == null ||
                sbn.getNotification().extras == null) return;

        String packageName = sbn.getPackageName();

        CharSequence title =
                sbn.getNotification().extras.getCharSequence("android.title");

        CharSequence text =
                sbn.getNotification().extras.getCharSequence("android.text");

        if (text == null) return;

        String messageText = text.toString();

        // Aynı mesajı tekrar analiz etme
        if (messageText.equals(lastProcessedText)) {
            Log.d(TAG, "Duplicate mesaj atlandı");
            return;
        }

        lastProcessedText = messageText;

        sendToBackend(packageName,
                title != null ? title.toString() : "",
                messageText);
    }

    private void sendToBackend(String appPackage, String title, String text) {

        AnalyzeRequest request =
                new AnalyzeRequest(appPackage, title, text);

        String json = gson.toJson(request);

        RequestBody body = RequestBody.create(
                json,
                MediaType.parse("application/json")
        );

        Request httpRequest = new Request.Builder()
                .url(BACKEND_URL)
                .post(body)
                .build();

        client.newCall(httpRequest).enqueue(new Callback() {

            @Override
            public void onFailure(Call call, IOException e) {
                Log.e(TAG, "Backend bağlantı hatası", e);
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {

                if (!response.isSuccessful()) {
                    Log.e(TAG, "Backend response başarısız: " + response.code());
                    return;
                }

                ResponseBody responseBodyObj = response.body();
                if (responseBodyObj == null) return;

                String responseBody = responseBodyObj.string();

                AnalyzeResponse res =
                        gson.fromJson(responseBody, AnalyzeResponse.class);

                if (res == null) return;

                int score = res.getRiskScore();
                List<String> reasonsList = res.getReasons();

                if (score >= 50) {

                    String reasonsText =
                            (reasonsList != null && !reasonsList.isEmpty())
                                    ? String.join(", ", reasonsList)
                                    : "Belirtilmedi";

                    Intent intent =
                            new Intent(FraudNotificationListenerService.this,
                                    FraudForegroundService.class);

                    intent.putExtra("risk_score", score);
                    intent.putExtra("risk_reasons", reasonsText);

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        startForegroundService(intent);
                    } else {
                        startService(intent);
                    }
                }
            }
        });
    }
}
