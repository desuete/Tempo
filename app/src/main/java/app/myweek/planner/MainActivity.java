package app.myweek.planner;
import android.app.Activity;
import android.os.Bundle;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.view.Window;
import android.graphics.Color;
public class MainActivity extends Activity {
  @Override public void onCreate(Bundle state) {
    super.onCreate(state);
    getWindow().requestFeature(Window.FEATURE_NO_TITLE);
    getWindow().setStatusBarColor(Color.rgb(20,18,29));
    getWindow().setNavigationBarColor(Color.rgb(20,18,29));
    WebView web = new WebView(this);
    web.setBackgroundColor(Color.rgb(20,18,29));
    WebSettings s = web.getSettings();
    s.setJavaScriptEnabled(true);
    s.setDomStorageEnabled(true);
    s.setDatabaseEnabled(true);
    web.setWebViewClient(new WebViewClient());
    setContentView(web);
    web.loadUrl("file:///android_asset/index.html");
  }
  @Override public void onBackPressed() { super.onBackPressed(); }
}
