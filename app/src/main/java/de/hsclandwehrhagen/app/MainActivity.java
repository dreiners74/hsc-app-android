package de.hsclandwehrhagen.app;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.UiModeManager;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

/**
 * HSC App für Android und Fire TV.
 *
 * Die App zeigt die Vereins-App (hsc-landwehrhagen.de/app/) im Vollbild an. Inhalte und
 * Updates kommen damit wie bisher direkt vom WordPress-Plugin „HSC App“; die APK muss nur
 * neu gebaut werden, wenn sich an diesem Rahmen etwas ändert.
 *
 * Fire TV: Steuerung mit der Fernbedienung (Steuerkreuz wählt Knöpfe und Links, OK öffnet,
 * Zurück geht eine Seite zurück). Die Seite erhält ?geraet=tv, damit sie sich auf den
 * Fernseher einstellen kann.
 */
public class MainActivity extends Activity {

    private static final String HOST = "www.hsc-landwehrhagen.de";
    private static final String START = "https://" + HOST + "/app/";

    private WebView web;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        web = new WebView(this);
        web.setBackgroundColor(Color.parseColor("#141414"));
        web.setFocusable(true);
        web.setFocusableInTouchMode(true);
        setContentView(web);

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);          // Anmeldung, Einstellungen, Zwischenspeicher der App
        s.setDatabaseEnabled(true);
        s.setLoadWithOverviewMode(true);
        s.setUseWideViewPort(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setUserAgentString(s.getUserAgentString() + " HSCApp-Android/" + BuildConfig.VERSION_NAME + (istTv() ? " TV" : ""));
        if (Build.VERSION.SDK_INT >= 21) {
            CookieManager.getInstance().setAcceptThirdPartyCookies(web, true);
        }
        CookieManager.getInstance().setAcceptCookie(true);

        web.setWebChromeClient(new WebChromeClient());
        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest req) {
                return extern(req.getUrl());
            }

            @SuppressWarnings("deprecation")
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return extern(Uri.parse(url));
            }
        });

        if (savedInstanceState != null) {
            web.restoreState(savedInstanceState);
        } else {
            web.loadUrl(START + (istTv() ? "?geraet=tv" : "?geraet=android"));
        }
        web.requestFocus(View.FOCUS_DOWN);
    }

    /** Links außerhalb der Vereins-Website (z. B. nuLiga, Maps, Telefon) im passenden Programm öffnen. */
    private boolean extern(Uri uri) {
        String host = uri.getHost() == null ? "" : uri.getHost();
        String schema = uri.getScheme() == null ? "" : uri.getScheme();
        if (("https".equals(schema) || "http".equals(schema)) && (host.equals(HOST) || host.equals("hsc-landwehrhagen.de"))) {
            return false; // in der App bleiben
        }
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, uri));
        } catch (ActivityNotFoundException e) {
            // Auf Fire TV gibt es oft keinen Browser: dann in der App anzeigen
            if ("https".equals(schema) || "http".equals(schema)) {
                return false;
            }
        }
        return true;
    }

    private boolean istTv() {
        UiModeManager ui = (UiModeManager) getSystemService(Context.UI_MODE_SERVICE);
        boolean tv = ui != null && ui.getCurrentModeType() == Configuration.UI_MODE_TYPE_TELEVISION;
        return tv || getPackageManager().hasSystemFeature("amazon.hardware.fire_tv");
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if ((keyCode == KeyEvent.KEYCODE_BACK || keyCode == KeyEvent.KEYCODE_ESCAPE) && web.canGoBack()) {
            web.goBack();
            return true;
        }
        // Menütaste der Fire-TV-Fernbedienung öffnet das Menü der App
        if (keyCode == KeyEvent.KEYCODE_MENU) {
            web.evaluateJavascript("(function(){var b=document.querySelector('[data-akt=\"menue\"],.menue-knopf,button[aria-label*=\"Menü\"]');if(b){b.click();}})()", null);
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        web.saveState(out);
    }

    @Override
    protected void onPause() {
        super.onPause();
        web.onPause();
        CookieManager.getInstance().flush();
    }

    @Override
    protected void onResume() {
        super.onResume();
        web.onResume();
    }

    @Override
    protected void onDestroy() {
        web.destroy();
        super.onDestroy();
    }
}
