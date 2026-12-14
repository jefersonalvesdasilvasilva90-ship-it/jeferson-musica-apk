package com.jeferson.musicapro;

import android.Manifest;
import android.app.Activity;
import android.content.*;
import android.content.pm.PackageManager;
import android.os.*;
import android.view.View;
import android.webkit.*;

public class MainActivity extends Activity {
    public static MainActivity instance;
    private BackgroundWebView webView;

    public static class BackgroundWebView extends WebView {
        public BackgroundWebView(Context c) { super(c); }
        @Override
        protected void onWindowVisibilityChanged(int v) { super.onWindowVisibilityChanged(View.VISIBLE); }
    }

    public class AndroidBridge {
        @JavascriptInterface
        public void updateTrack(String title, String artist, String art) {
            Intent i = new Intent(MainActivity.this, MusicService.class);
            i.setAction("UPDATE");
            i.putExtra("title", title);
            i.putExtra("artist", artist);
            i.putExtra("art", art);
            startService(i);
        }
    }

    public void runJsCommand(String cmd) {
        runOnUiThread(() -> {
            if (webView == null) return;
            if ("PREV".equals(cmd)) webView.evaluateJavascript("prevTrack()", null);
            else if ("PLAY".equals(cmd)) webView.evaluateJavascript("togglePlay()", null);
            else if ("NEXT".equals(cmd)) webView.evaluateJavascript("nextTrack()", null);
        });
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        instance = this;

        if (Build.VERSION.SDK_INT >= 33) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 101);
            }
        }

        Intent i = new Intent(this, MusicService.class);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(i);
        else startService(i);

        webView = new BackgroundWebView(this);
        WebSettings s = webView.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setUserAgentString("Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/122.0.0.0 Mobile Safari/537.36");

        webView.addJavascriptInterface(new AndroidBridge(), "AndroidApp");
        webView.setWebViewClient(new WebViewClient());
        webView.setWebChromeClient(new WebChromeClient());
        setContentView(webView);
        webView.loadUrl(new String(android.util.Base64.decode("aHR0cHM6Ly9qZWZlcnNvbi1tdXNpYy1wcm8udmVyY2VsLmFwcA==", 0)));
    }

    @Override
    public void onBackPressed() {
        if (webView.canGoBack()) webView.goBack();
        else moveTaskToBack(true);
    }
}
