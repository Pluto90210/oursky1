package us.sky;
import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.*;
import android.os.Bundle;
import android.webkit.*;

public class Main extends Activity {
  @Override protected void onCreate(Bundle s) {
    super.onCreate(s);
    WebView w = new WebView(this);
    w.getSettings().setJavaScriptEnabled(true);
    w.getSettings().setDomStorageEnabled(true);
    w.setWebViewClient(new WebViewClient());
    w.setWebChromeClient(new WebChromeClient());
    setContentView(w);
    w.loadUrl(Doodle.SITE + "/?me=her");
  }
  @Override protected void onStop() {
    super.onStop();
    int[] ids = AppWidgetManager.getInstance(this).getAppWidgetIds(new ComponentName(this, Doodle.class));
    sendBroadcast(new Intent(this, Doodle.class).setAction(AppWidgetManager.ACTION_APPWIDGET_UPDATE).putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids));
  }
}
