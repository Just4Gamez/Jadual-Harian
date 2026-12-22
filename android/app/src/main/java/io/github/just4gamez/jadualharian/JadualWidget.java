package io.github.just4gamez.jadualharian;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.widget.RemoteViews;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Widget skrin utama: senarai tugasan hari ini. Tekan untuk buka apps. */
public class JadualWidget extends AppWidgetProvider {
    static final String PREFS = "jadual_widget";

    @Override
    public void onUpdate(Context ctx, AppWidgetManager mgr, int[] ids) {
        SharedPreferences p = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        String hariIni = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
        String tarikh = p.getString("tarikh", "");
        String tajuk = p.getString("tajuk", "Hari ini");
        String baris = p.getString("baris", "");
        if (!hariIni.equals(tarikh)) {
            tajuk = "Hari ini";
            baris = "Buka Jadual Harian untuk lihat senarai hari ini";
        }
        Intent buka = new Intent(ctx, MainActivity.class);
        buka.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pi = PendingIntent.getActivity(ctx, 0, buka, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        for (int id : ids) {
            RemoteViews v = new RemoteViews(ctx.getPackageName(), R.layout.widget_jadual);
            v.setTextViewText(R.id.widget_tajuk, tajuk);
            v.setTextViewText(R.id.widget_baris, baris);
            v.setOnClickPendingIntent(R.id.widget_akar, pi);
            mgr.updateAppWidget(id, v);
        }
    }
}
