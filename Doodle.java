package us.sky;
import android.app.PendingIntent;
import android.appwidget.*;
import android.content.*;
import android.graphics.*;
import android.util.Base64;
import android.widget.RemoteViews;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.*;
import org.json.*;

public class Doodle extends AppWidgetProvider {
  static final String URL_ = "PASTE_SUPABASE_URL";
  static final String KEY = "PASTE_PUBLISHABLE_KEY";
  static final String CODE = "PASTE_SECRET_CODE";
  static final String SITE = "PASTE_VERCEL_URL";

  @Override public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
    final PendingResult done = goAsync();
    new Thread(() -> {
      try {
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.widget);
        v.setOnClickPendingIntent(R.id.open, PendingIntent.getActivity(c, 0, new Intent(c, Main.class), PendingIntent.FLAG_IMMUTABLE));
        RemoteViews.RemoteCollectionItems.Builder list = new RemoteViews.RemoteCollectionItems.Builder().setViewTypeCount(3);
        long n = 0;
        String img = get("her");
        if (img != null) {
          byte[] d = Base64.decode(img.substring(img.indexOf(',') + 1), Base64.DEFAULT);
          RemoteViews r = new RemoteViews(c.getPackageName(), R.layout.pic);
          r.setImageViewBitmap(R.id.img, BitmapFactory.decodeByteArray(d, 0, d.length));
          list.addItem(n++, r);
        }
        list.addItem(n++, new RemoteViews(c.getPackageName(), R.layout.clocks));
        String st = get("st_him");
        if (st != null) list.addItem(n++, row(c, "He says: " + new JSONTokener(st).nextValue()));
        String cal = get("cal");
        if (cal != null) {
          JSONArray a = new JSONArray((String) cal);
          SimpleDateFormat f = new SimpleDateFormat("EEE d, HH:mm", Locale.US);
          f.setTimeZone(TimeZone.getTimeZone("America/Asuncion"));
          for (int i = 0; i < a.length(); i++) {
            JSONObject e = a.getJSONObject(i);
            if (e.getLong("t") > System.currentTimeMillis() - 3600000)
              list.addItem(n++, row(c, f.format(new Date(e.getLong("t"))) + "  " + e.getString("x") + " (" + e.getString("w") + ")"));
          }
        }
        v.setRemoteAdapter(R.id.list, list.build());
        m.updateAppWidget(ids, v);
      } catch (Exception e) { }
      done.finish();
    }).start();
  }

  static RemoteViews row(Context c, String text) {
    RemoteViews r = new RemoteViews(c.getPackageName(), R.layout.row);
    r.setTextViewText(R.id.text, text);
    return r;
  }

  static String get(String slot) throws Exception {
    HttpURLConnection h = (HttpURLConnection) new URL(URL_ + "/rest/v1/rpc/get_doodle").openConnection();
    h.setConnectTimeout(2000); h.setReadTimeout(2000);
    h.setRequestMethod("POST"); h.setDoOutput(true);
    h.setRequestProperty("apikey", KEY);
    h.setRequestProperty("Content-Type", "application/json");
    h.getOutputStream().write(("{\"s\":\"" + CODE + ":" + slot + "\"}").getBytes(StandardCharsets.UTF_8));
    String t = new Scanner(h.getInputStream(), "UTF-8").useDelimiter("\\A").next();
    Object o = new JSONTokener(t).nextValue();
    return o instanceof String ? (String) o : null;
  }
}
