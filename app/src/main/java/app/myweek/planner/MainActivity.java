package app.myweek.planner;

import android.app.Activity;
import android.app.DownloadManager;
import android.content.Context;
import android.net.Uri;
import android.os.Environment;
import android.webkit.JavascriptInterface;

public class MainActivity extends Activity {
  @Override public void onCreate(android.os.Bundle state) {
    super.onCreate(state);
    getWindow().setStatusBarColor(android.graphics.Color.rgb(16,14,24));
    getWindow().setNavigationBarColor(android.graphics.Color.rgb(16,14,24));
    android.webkit.WebView web = new android.webkit.WebView(this);
    web.setBackgroundColor(android.graphics.Color.rgb(16,14,24));
    android.webkit.WebSettings settings = web.getSettings();
    settings.setJavaScriptEnabled(true);
    settings.setDomStorageEnabled(true);
    settings.setDatabaseEnabled(true);
    web.addJavascriptInterface(new UpdateBridge(this), "MyWeekUpdater");
    web.setWebViewClient(new android.webkit.WebViewClient() {
      @Override public boolean shouldOverrideUrlLoading(android.webkit.WebView view, android.webkit.WebResourceRequest request) {
        return openOutside(request.getUrl());
      }
      @Override public boolean shouldOverrideUrlLoading(android.webkit.WebView view, String url) {
        return openOutside(Uri.parse(url));
      }
      private boolean openOutside(Uri uri) {
        if ("file".equals(uri.getScheme()) && uri.toString().startsWith("file:///android_asset/")) return false;
        try {
          startActivity(new android.content.Intent(android.content.Intent.ACTION_VIEW, uri));
        } catch (Exception ignored) { }
        return true;
      }
    });
    setContentView(web);
    web.loadUrl("file:///android_asset/index.html");
  }

  public static class UpdateBridge {
    private final Activity activity;
    UpdateBridge(Activity activity) { this.activity = activity; }

    @JavascriptInterface
    public void downloadAndInstall(String rawUrl, String version) {
      try {
        Uri uri = Uri.parse(rawUrl);
        String host = uri.getHost();
        if (!"https".equals(uri.getScheme()) || host == null ||
            !(host.equals("github.com") || host.equals("objects.githubusercontent.com") ||
              host.endsWith(".githubusercontent.com"))) return;

        DownloadManager.Request request = new DownloadManager.Request(uri);
        request.setMimeType("application/vnd.android.package-archive");
        request.setTitle("myweek. " + version);
        request.setDescription("Se descarcă actualizarea. Apasă notificarea când se termină.");
        request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
        request.setAllowedOverMetered(true);
        request.setAllowedOverRoaming(false);
        request.setDestinationInExternalPublicDir(
            Environment.DIRECTORY_DOWNLOADS, "myweek-" + version + ".apk");

        DownloadManager manager = (DownloadManager) activity.getSystemService(Context.DOWNLOAD_SERVICE);
        manager.enqueue(request);
        activity.runOnUiThread(() ->
            android.widget.Toast.makeText(activity, "Descărcarea a început. Deschide notificarea pentru instalare.", android.widget.Toast.LENGTH_LONG).show());
      } catch (Exception e) {
        activity.runOnUiThread(() ->
            android.widget.Toast.makeText(activity, "Nu am putut porni descărcarea update-ului.", android.widget.Toast.LENGTH_LONG).show());
      }
    }
  }

  @Override public void onBackPressed() {
    super.onBackPressed();
  }
}