package io.github.just4gamez.jadualharian;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import androidx.core.content.FileProvider;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Kemas kini apps sendiri: semak release "apk-terkini" di GitHub, muat turun APK baharu
 * dan buka pemasang Android. Pengguna masih perlu tekan Pasang pada skrin Android.
 */
@CapacitorPlugin(name = "Kemaskini")
public class KemaskiniPlugin extends Plugin {

    static final String API = "https://api.github.com/repos/Just4Gamez/Jadual-Harian/releases/tags/apk-terkini";
    static final String HOS_APK = "https://github.com/Just4Gamez/Jadual-Harian/releases/download/apk-terkini/";

    private long kodSemasa() {
        try {
            Context ctx = getContext();
            PackageInfo pi = ctx.getPackageManager().getPackageInfo(ctx.getPackageName(), 0);
            return Build.VERSION.SDK_INT >= 28 ? pi.getLongVersionCode() : pi.versionCode;
        } catch (Exception e) {
            return 0;
        }
    }

    @PluginMethod
    public void versi(PluginCall call) {
        JSObject r = new JSObject();
        r.put("kod", kodSemasa());
        try {
            Context ctx = getContext();
            r.put("nama", ctx.getPackageManager().getPackageInfo(ctx.getPackageName(), 0).versionName);
        } catch (Exception e) {
            r.put("nama", "");
        }
        call.resolve(r);
    }

    @PluginMethod
    public void semak(PluginCall call) {
        new Thread(() -> {
            HttpURLConnection c = null;
            try {
                c = (HttpURLConnection) new URL(API).openConnection();
                c.setConnectTimeout(15000);
                c.setReadTimeout(15000);
                c.setRequestProperty("Accept", "application/vnd.github+json");
                c.setRequestProperty("User-Agent", "JadualHarian");
                if (c.getResponseCode() != 200) {
                    call.reject("Tiada sambungan", "RANGKAIAN");
                    return;
                }
                StringBuilder sb = new StringBuilder();
                try (BufferedReader br = new BufferedReader(new InputStreamReader(c.getInputStream(), "UTF-8"))) {
                    String l;
                    while ((l = br.readLine()) != null) sb.append(l).append('\n');
                }
                JSONObject j = new JSONObject(sb.toString());
                long kod = 0;
                Matcher m = Pattern.compile("kod:\\s*(\\d+)").matcher(j.optString("body", ""));
                if (m.find()) kod = Long.parseLong(m.group(1));
                String url = "";
                JSONArray as = j.optJSONArray("assets");
                if (as != null) {
                    for (int i = 0; i < as.length(); i++) {
                        JSONObject a = as.getJSONObject(i);
                        if (a.optString("name").endsWith(".apk")) {
                            url = a.optString("browser_download_url");
                            break;
                        }
                    }
                }
                JSObject r = new JSObject();
                r.put("kod", kod);
                r.put("semasa", kodSemasa());
                r.put("ada", kod > kodSemasa() && url.startsWith(HOS_APK));
                r.put("url", url);
                call.resolve(r);
            } catch (Exception e) {
                call.reject("Tak dapat semak", "RANGKAIAN");
            } finally {
                if (c != null) c.disconnect();
            }
        }).start();
    }

    @PluginMethod
    public void bolehPasang(PluginCall call) {
        JSObject r = new JSObject();
        r.put("boleh", Build.VERSION.SDK_INT < 26 || getContext().getPackageManager().canRequestPackageInstalls());
        call.resolve(r);
    }

    @PluginMethod
    public void bukaIzin(PluginCall call) {
        if (Build.VERSION.SDK_INT >= 26) {
            Intent i = new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:" + getContext().getPackageName()));
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            getContext().startActivity(i);
        }
        call.resolve(new JSObject());
    }

    @PluginMethod
    public void pasang(PluginCall call) {
        String url = call.getString("url", "");
        // Hanya APK dari release apps ini sendiri
        if (!url.startsWith(HOS_APK) || !url.endsWith(".apk")) {
            call.reject("Pautan tidak sah", "URL");
            return;
        }
        if (Build.VERSION.SDK_INT >= 26 && !getContext().getPackageManager().canRequestPackageInstalls()) {
            call.reject("Perlu izin pasang apps", "IZIN");
            return;
        }
        new Thread(() -> {
            HttpURLConnection c = null;
            try {
                File dir = new File(getContext().getCacheDir(), "kemaskini");
                dir.mkdirs();
                File f = new File(dir, "jadual-harian.apk");
                String u = url;
                for (int n = 0; n < 5; n++) {
                    c = (HttpURLConnection) new URL(u).openConnection();
                    c.setInstanceFollowRedirects(false);
                    c.setConnectTimeout(20000);
                    c.setReadTimeout(30000);
                    c.setRequestProperty("User-Agent", "JadualHarian");
                    int code = c.getResponseCode();
                    if (code >= 300 && code < 400) {
                        String loc = c.getHeaderField("Location");
                        c.disconnect();
                        if (loc == null || !loc.startsWith("https://")) throw new Exception("redirect");
                        u = loc;
                        continue;
                    }
                    if (code != 200) throw new Exception("http " + code);
                    break;
                }
                long jumlah = c.getContentLengthLong();
                long dapat = 0;
                int akhir = -1;
                try (InputStream in = c.getInputStream(); OutputStream out = new FileOutputStream(f)) {
                    byte[] b = new byte[64 * 1024];
                    int r;
                    while ((r = in.read(b)) > 0) {
                        out.write(b, 0, r);
                        dapat += r;
                        if (jumlah > 0) {
                            int p = (int) (dapat * 100 / jumlah);
                            if (p != akhir) {
                                akhir = p;
                                JSObject ev = new JSObject();
                                ev.put("peratus", p);
                                notifyListeners("muat", ev);
                            }
                        }
                    }
                }
                Uri uri = FileProvider.getUriForFile(getContext(), getContext().getPackageName() + ".fileprovider", f);
                Intent i = new Intent(Intent.ACTION_VIEW);
                i.setDataAndType(uri, "application/vnd.android.package-archive");
                i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
                getContext().startActivity(i);
                call.resolve(new JSObject());
            } catch (Exception e) {
                call.reject("Muat turun gagal", "MUAT");
            } finally {
                if (c != null) c.disconnect();
            }
        }).start();
    }
}
