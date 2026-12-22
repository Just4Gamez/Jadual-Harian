package io.github.just4gamez.jadualharian;

import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

/** Simpan senarai hari ini untuk widget skrin utama, kemudian segarkan widget. */
@CapacitorPlugin(name = "JadualWidget")
public class JadualWidgetPlugin extends Plugin {

    @PluginMethod
    public void simpan(PluginCall call) {
        Context ctx = getContext();
        SharedPreferences.Editor e = ctx.getSharedPreferences(JadualWidget.PREFS, Context.MODE_PRIVATE).edit();
        e.putString("tajuk", call.getString("tajuk", "Hari ini"));
        e.putString("baris", call.getString("baris", ""));
        e.putString("tarikh", call.getString("tarikh", ""));
        e.apply();
        AppWidgetManager mgr = AppWidgetManager.getInstance(ctx);
        int[] ids = mgr.getAppWidgetIds(new ComponentName(ctx, JadualWidget.class));
        if (ids != null && ids.length > 0) {
            Intent i = new Intent(ctx, JadualWidget.class);
            i.setAction(AppWidgetManager.ACTION_APPWIDGET_UPDATE);
            i.putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids);
            ctx.sendBroadcast(i);
        }
        call.resolve(new JSObject());
    }
}
