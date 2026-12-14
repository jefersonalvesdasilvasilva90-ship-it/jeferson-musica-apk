package com.jeferson.musicapro;
import android.app.Activity;
import android.content.*;
import android.os.*;
import android.view.View;
import android.webkit.*;
public class MainActivity extends Activity {
    private BackgroundWebView webView;
    public static class BackgroundWebView extends WebView {
        public BackgroundWebView(Context c) { super(c); }
        @Override
        protected void onWindowVisibilityChanged(int v) { super.onWindowVisibilityChanged(View.VISIBLE); }
    }
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        Intent i = new Intent(this, MusicService.class);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(i); else startService(i);
        webView = new BackgroundWebView(this);
        WebSettings s = webView.getSettings();
        s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true); s.setMediaPlaybackRequiresUserGesture(false);
        s.setUserAgentString("Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/122.0.0.0 Mobile Safari/537.36");
        webView.setWebViewClient(new WebViewClient());
        webView.setWebChromeClient(new WebChromeClient());
        setContentView(webView);
        webView.loadUrl(new String(android.util.Base64.decode("aHR0cHM6Ly9qZWZlcnNvbi1tdXNpYy1wcm8udmVyY2VsLmFwcA==", 0)));
    }
    @Override
    public void onBackPressed() { if (webView.canGoBack()) webView.goBack(); else moveTaskToBack(true); }
}
