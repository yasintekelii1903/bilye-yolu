package com.bilyeyolu.marblepath;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.webkit.RenderProcessGoneDetail;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.window.OnBackInvokedDispatcher;
import androidx.webkit.WebViewAssetLoader;
import androidx.webkit.WebViewClientCompat;

/** Oyunu paketin içindeki dosyalardan açar; internet yalnızca sıralama ve yedek için kullanılır. */
public class MainActivity extends Activity {
    private static final String ADRES = "https://appassets.androidplatform.net/assets/index.html";
    private WebView web;
    private int ust, alt;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        web = new WebView(this);
        web.setBackgroundColor(Color.rgb(11, 16, 38));
        web.setOverScrollMode(View.OVER_SCROLL_NEVER);
        web.setLongClickable(false);
        web.setHapticFeedbackEnabled(false);
        setContentView(web);

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(false);
        s.setTextZoom(100);

        final WebViewAssetLoader yukleyici = new WebViewAssetLoader.Builder()
                .addPathHandler("/assets/", new WebViewAssetLoader.AssetsPathHandler(this)).build();
        web.setWebViewClient(new WebViewClientCompat() {
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest r) {
                return yukleyici.shouldInterceptRequest(r.getUrl());
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                Uri u = r.getUrl();
                if (WebViewAssetLoader.DEFAULT_DOMAIN.equals(u.getHost())) return false;
                try { startActivity(new Intent(Intent.ACTION_VIEW, u)); } catch (Exception ignored) { }
                return true;
            }

            @Override
            public void onPageFinished(WebView v, String url) { paylariYaz(); }

            @Override
            public boolean onRenderProcessGone(WebView v, RenderProcessGoneDetail d) {
                recreate(); // Bellek azalınca sayfa kapanırsa oyun çökmesin, yeniden açılsın
                return true;
            }
        });

        web.setOnApplyWindowInsetsListener((v, i) -> {
            int klavye = 0;
            if (Build.VERSION.SDK_INT >= 30) {
                android.graphics.Insets c = i.getInsets(WindowInsets.Type.displayCutout());
                ust = c.top; alt = c.bottom;
                klavye = i.getInsets(WindowInsets.Type.ime()).bottom;
            } else if (Build.VERSION.SDK_INT >= 28 && i.getDisplayCutout() != null) {
                ust = i.getDisplayCutout().getSafeInsetTop();
                alt = i.getDisplayCutout().getSafeInsetBottom();
            }
            ((android.widget.FrameLayout.LayoutParams) v.getLayoutParams()).bottomMargin = klavye;
            v.requestLayout();
            paylariYaz();
            return i;
        });

        if (Build.VERSION.SDK_INT >= 33) {
            getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                    OnBackInvokedDispatcher.PRIORITY_DEFAULT, this::geri);
        }
        web.loadUrl(ADRES);
    }

    /** Çentik payını sayfaya bildirir (eski WebView sürümleri bunu kendisi vermiyor). */
    private void paylariYaz() {
        float d = getResources().getDisplayMetrics().density;
        web.evaluateJavascript("(function(){var s=document.documentElement.style;s.setProperty('--st','"
                + Math.round(ust / d) + "px');s.setProperty('--sb','" + Math.round(alt / d)
                + "px');window.dispatchEvent(new Event('resize'))})()", null);
    }

    private void geri() {
        web.evaluateJavascript("window.__back?window.__back():'exit'", r -> {
            if (r == null || r.contains("exit") || r.equals("null")) moveTaskToBack(true);
        });
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() { geri(); }

    private void tamEkran() {
        if (Build.VERSION.SDK_INT >= 30) {
            getWindow().setDecorFitsSystemWindows(false);
            WindowInsetsController c = getWindow().getInsetsController();
            if (c != null) {
                c.hide(WindowInsets.Type.systemBars());
                c.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            }
        } else {
            getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                    | View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    | View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
        }
    }

    @Override
    public void onWindowFocusChanged(boolean odak) {
        super.onWindowFocusChanged(odak);
        if (odak) tamEkran();
    }

    @Override
    protected void onPause() { web.onPause(); super.onPause(); }

    @Override
    protected void onResume() { super.onResume(); web.onResume(); }

    @Override
    protected void onDestroy() { web.destroy(); super.onDestroy(); }
}
