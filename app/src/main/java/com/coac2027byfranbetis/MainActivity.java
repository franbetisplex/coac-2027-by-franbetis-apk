package com.coac2027byfranbetis;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

public class MainActivity extends Activity {

    private static final String START_URL = "https://carnavaldecadiz2027.base44.app/";
    private static final String BACKGROUND = "#0B0F0C";
    private static final boolean DPAD = false;

    private WebView web;
    private AppChrome chrome;
    private View customView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Window window = getWindow();
        window.setStatusBarColor(Color.parseColor(BACKGROUND));
        window.setNavigationBarColor(Color.parseColor(BACKGROUND));

        web = new WebView(this);
        web.setBackgroundColor(Color.parseColor(BACKGROUND));

        WebSettings settings = web.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setUseWideViewPort(true);
        settings.setLoadWithOverviewMode(true);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);

        web.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String loadedUrl) {
                injectDpad();
            }
        });
        chrome = new AppChrome();
        web.setWebChromeClient(chrome);

        setContentView(web);
        web.requestFocus();
        web.loadUrl(START_URL);
    }

    // El mando a distancia se traduce en flechas y OK dentro de la web.
    @Override
    public boolean dispatchKeyEvent(android.view.KeyEvent event) {
        if (DPAD && event.getAction() == android.view.KeyEvent.ACTION_DOWN) {
            String code = dpadCode(event.getKeyCode());
            if (code != null) {
                web.evaluateJavascript("window.__tvKey && window.__tvKey('" + code + "')", null);
                return true;
            }
        }
        return super.dispatchKeyEvent(event);
    }

    private String dpadCode(int keyCode) {
        switch (keyCode) {
            case android.view.KeyEvent.KEYCODE_DPAD_UP:
                return "ArrowUp";
            case android.view.KeyEvent.KEYCODE_DPAD_DOWN:
                return "ArrowDown";
            case android.view.KeyEvent.KEYCODE_DPAD_LEFT:
                return "ArrowLeft";
            case android.view.KeyEvent.KEYCODE_DPAD_RIGHT:
                return "ArrowRight";
            case android.view.KeyEvent.KEYCODE_DPAD_CENTER:
            case android.view.KeyEvent.KEYCODE_ENTER:
                return "Enter";
            default:
                return null;
        }
    }

    private void injectDpad() {
        if (!DPAD || web == null) return;
        try {
            java.io.InputStream input = getAssets().open("tv.js");
            java.io.ByteArrayOutputStream buffer = new java.io.ByteArrayOutputStream();
            byte[] chunk = new byte[4096];
            int read;
            while ((read = input.read(chunk)) > 0) {
                buffer.write(chunk, 0, read);
            }
            input.close();
            web.evaluateJavascript(buffer.toString("UTF-8"), null);
        } catch (java.io.IOException ignored) {
            // sin navegación por mando si el recurso no está disponible
        }
    }

    private void exitFullscreen() {
        if (customView != null) {
            ViewGroup parent = (ViewGroup) customView.getParent();
            if (parent != null) {
                parent.removeView(customView);
            }
            customView = null;
        }
        if (chrome != null && chrome.callback != null) {
            chrome.callback.onCustomViewHidden();
            chrome.callback = null;
        }
        setContentView(web);
        web.requestFocus();
    }

    private class AppChrome extends WebChromeClient {
        CustomViewCallback callback;

        @Override
        public void onShowCustomView(View view, CustomViewCallback viewCallback) {
            customView = view;
            callback = viewCallback;
            setContentView(view);
        }

        @Override
        public void onHideCustomView() {
            exitFullscreen();
        }
    }

    @Override
    public void onBackPressed() {
        if (customView != null) {
            exitFullscreen();
        } else if (web != null && web.canGoBack()) {
            web.goBack();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onDestroy() {
        if (web != null) {
            web.destroy();
        }
        super.onDestroy();
    }
}
