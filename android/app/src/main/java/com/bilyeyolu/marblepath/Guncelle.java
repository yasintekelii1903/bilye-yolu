package com.bilyeyolu.marblepath;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.util.Log;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import com.google.android.play.core.appupdate.AppUpdateInfo;
import com.google.android.play.core.appupdate.AppUpdateManager;
import com.google.android.play.core.appupdate.AppUpdateManagerFactory;
import com.google.android.play.core.appupdate.AppUpdateOptions;
import com.google.android.play.core.install.model.ActivityResult;
import com.google.android.play.core.install.model.AppUpdateType;
import com.google.android.play.core.install.model.UpdateAvailability;

/**
 * Google Play'de bu oyuncuya açık yeni sürüm varsa oyuna haber verir (window.__guncel) ve
 * "Güncelle"ye basılınca Play'in kendi güncelleme ekranını açar. Play dışından kurulan pakette sessiz kalır.
 */
final class Guncelle {
    private static final String ETIKET = "BilyeGuncelle";
    static final int ISTEK = 4101;

    private final Activity a;
    private final WebView web;
    private final AppUpdateManager yonetici;

    Guncelle(Activity a, WebView w) {
        this.a = a;
        web = w;
        yonetici = AppUpdateManagerFactory.create(a);
        w.addJavascriptInterface(new Kopru(), "AndroidGuncelle");
    }

    private class Kopru {
        @JavascriptInterface public void kontrol() { a.runOnUiThread(Guncelle.this::kontrolIc); }
        @JavascriptInterface public void baslat() { a.runOnUiThread(Guncelle.this::baslatIc); }
    }

    private boolean kapali() { return a.isFinishing() || a.isDestroyed(); }

    private void kontrolIc() {
        yonetici.getAppUpdateInfo().addOnSuccessListener(b -> {
            if (!kapali() && b.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE) {
                web.evaluateJavascript("window.__guncel&&window.__guncel()", null);
            }
        }).addOnFailureListener(e -> Log.i(ETIKET, "kontrol: " + e.getMessage()));
    }

    private void baslatIc() {
        yonetici.getAppUpdateInfo().addOnSuccessListener(b -> {
            if (!kapali() && !(b.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE) && ekraniAc(b))) magaza();
        }).addOnFailureListener(e -> { if (!kapali()) magaza(); });
    }

    /** Oyuncu güncelleme sürerken uygulamadan çıkıp dönerse Play ekranı kaldığı yerden sürer. */
    void devam() {
        yonetici.getAppUpdateInfo().addOnSuccessListener(b -> {
            if (!kapali() && b.updateAvailability() == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS) ekraniAc(b);
        });
    }

    void sonuc(int kod) { if (kod == ActivityResult.RESULT_IN_APP_UPDATE_FAILED) magaza(); }

    private boolean ekraniAc(AppUpdateInfo b) {
        try {
            return yonetici.startUpdateFlowForResult(b, a,
                    AppUpdateOptions.newBuilder(AppUpdateType.IMMEDIATE).build(), ISTEK);
        } catch (Exception e) {
            Log.w(ETIKET, "ekran: " + e.getMessage());
            return false;
        }
    }

    /** Play'in güncelleme ekranı açılamazsa oyunun mağaza sayfası açılır. */
    private void magaza() {
        String p = a.getPackageName();
        try {
            a.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=" + p)).setPackage("com.android.vending"));
        } catch (Exception e) {
            try {
                a.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=" + p)));
            } catch (Exception ignored) { }
        }
    }
}
