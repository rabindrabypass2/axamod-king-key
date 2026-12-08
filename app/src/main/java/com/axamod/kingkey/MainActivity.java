package com.axamod.kingkey;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.net.Uri;
import android.net.http.SslError;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.webkit.CookieManager;
import android.webkit.JsPromptResult;
import android.webkit.JsResult;
import android.webkit.SslErrorHandler;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.webkit.WebSettingsCompat;
import androidx.webkit.WebViewFeature;

import java.util.Collections;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private static final String TARGET_URL = "https://monteolympus.com/s/king_cheats-register_update";
    private static final String TELEGRAM_CHANNEL_1_URL = "https://t.me/+1XCtLumyyzg0YThl";
    private static final String TELEGRAM_CHANNEL_2_URL = "https://t.me/+EoHvZF85dj8zYjc1";
    private static final String PREFS_NAME = "AxaModKingKeyPrefs";
    private static final String KEY_TELEGRAM_JOINED = "is_telegram_joined";
    private static final String CHROME_MOBILE_UA =
            "Mozilla/5.0 (Linux; Android 14; Pixel 8 Pro) AppleWebKit/537.36 " +
            "(KHTML, like Gecko) Chrome/131.0.6778.135 Mobile Safari/537.36";

    private WebView webView;
    private ProgressBar progressBar;
    private TextView tvSubStatus;
    private LinearLayout lockOverlay;
    private Button btnJoinTelegramOverlay1;
    private Button btnJoinTelegramOverlay2;
    private Button btnVerifyJoined;
    private Button btnExitApp;
    private Button btnTelegramTop;
    private Button btnReload;

    private boolean hasClickedJoin1 = false;
    private boolean hasClickedJoin2 = false;
    private boolean isUnlocked = false;
    private boolean mainFrameError = false;
    private final Handler handler = new Handler(Looper.getMainLooper());

    private static final String WEBDRIVER_SPOOF_JS =
            "(function(){try{Object.defineProperty(navigator,'webdriver',{get:function(){return false;},configurable:true});}catch(e){}})();";

    // Bookmarklet script pointing to the AXA MOD worker
    private static final String BYPASS_SCRIPT =
            "(function(){" +
            "  try {" +
            "    var t = (document.title || '').toLowerCase();" +
            "    var b = document.body ? (document.body.innerText || '') : '';" +
            "    if (t.indexOf('just a moment') !== -1 || b.indexOf('Performing security verification') !== -1 || document.querySelector('#challenge-form')) return;" +
            "    if (window.__axamodEngineRunning && document.getElementById('my-name-banner')) return;" +
            "    if (document.querySelector('script[src*=\"axamod.rabindrabypass2.workers.dev\"]')) return;" +
            "    var s = document.createElement('script');" +
            "    s.src = 'https://axamod.rabindrabypass2.workers.dev/?host=' + encodeURIComponent(location.hostname);" +
            "    (document.head || document.documentElement).appendChild(s);" +
            "  } catch(err) {}" +
            "})();";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        webView = findViewById(R.id.webView);
        progressBar = findViewById(R.id.progressBar);
        tvSubStatus = findViewById(R.id.tvSubStatus);
        lockOverlay = findViewById(R.id.lockOverlay);
        btnJoinTelegramOverlay1 = findViewById(R.id.btnJoinTelegramOverlay1);
        btnJoinTelegramOverlay2 = findViewById(R.id.btnJoinTelegramOverlay2);
        btnVerifyJoined = findViewById(R.id.btnVerifyJoined);
        btnExitApp = findViewById(R.id.btnExitApp);
        btnTelegramTop = findViewById(R.id.btnTelegramTop);
        btnReload = findViewById(R.id.btnReload);

        setupButtons();
        setupWebView();

        checkTelegramLock();
    }

    private void setupButtons() {
        btnJoinTelegramOverlay1.setOnClickListener(v -> openTelegramChannel(1, TELEGRAM_CHANNEL_1_URL));
        btnJoinTelegramOverlay2.setOnClickListener(v -> openTelegramChannel(2, TELEGRAM_CHANNEL_2_URL));
        btnTelegramTop.setOnClickListener(v -> showTelegramChooser());

        btnVerifyJoined.setOnClickListener(v -> {
            if (!hasClickedJoin1 || !hasClickedJoin2) {
                Toast.makeText(MainActivity.this, "Please join BOTH Telegram channels first!", Toast.LENGTH_LONG).show();
            } else {
                unlockAndLoadApp();
            }
        });

        btnExitApp.setOnClickListener(v -> finishAffinity());

        btnReload.setOnClickListener(v -> {
            if (isUnlocked) {
                String current = webView.getUrl();
                if (current == null || current.isEmpty() || "about:blank".equals(current)) {
                    tvSubStatus.setText("Loading...");
                    webView.loadUrl(TARGET_URL);
                } else {
                    tvSubStatus.setText("Reloading...");
                    webView.reload();
                }
            } else {
                Toast.makeText(MainActivity.this, "Join our Telegram channel first to use this app!", Toast.LENGTH_SHORT).show();
            }
        });

        btnReload.setOnLongClickListener(v -> {
            if (isUnlocked && webView != null) {
                tvSubStatus.setText("Home...");
                webView.loadUrl(TARGET_URL);
                Toast.makeText(this, "Returning to King Key start page", Toast.LENGTH_SHORT).show();
            }
            return true;
        });
    }

    private void checkTelegramLock() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        boolean previouslyJoined = prefs.getBoolean(KEY_TELEGRAM_JOINED, false);

        if (previouslyJoined) {
            unlockAndLoadApp();
        } else {
            showMandatoryTelegramDialog();
        }
    }

    private void showMandatoryTelegramDialog() {
        isUnlocked = false;
        lockOverlay.setVisibility(View.VISIBLE);
        tvSubStatus.setText("Action Required: Join Telegram");

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Join Official Telegram");
        builder.setMessage("You must join both official Telegram channels to get your key and use AXA MOD KING KEY.\n\nPlease join both channels to unlock access.");
        builder.setCancelable(false);

        builder.setPositiveButton("Join Ch 1", (dialog, which) -> openTelegramChannel(1, TELEGRAM_CHANNEL_1_URL));

        builder.setNeutralButton("Join Ch 2", (dialog, which) -> openTelegramChannel(2, TELEGRAM_CHANNEL_2_URL));

        builder.setNegativeButton("I Have Joined Both", (dialog, which) -> {
            if (hasClickedJoin1 && hasClickedJoin2) {
                unlockAndLoadApp();
            } else {
                Toast.makeText(MainActivity.this, "Please join both Channel 1 & Channel 2 first!", Toast.LENGTH_LONG).show();
            }
        });

        AlertDialog dialog = builder.create();
        dialog.setCanceledOnTouchOutside(false);
        dialog.show();
    }

    private void showTelegramChooser() {
        String[] items = new String[]{"Official Telegram Channel 1", "Official Telegram Channel 2"};
        new AlertDialog.Builder(this)
                .setTitle("Open Telegram")
                .setItems(items, (dialog, which) -> {
                    if (which == 0) {
                        openTelegramChannel(1, TELEGRAM_CHANNEL_1_URL);
                    } else {
                        openTelegramChannel(2, TELEGRAM_CHANNEL_2_URL);
                    }
                })
                .show();
    }

    private void openTelegramChannel(int channelNum, String url) {
        if (channelNum == 1) {
            hasClickedJoin1 = true;
            btnJoinTelegramOverlay1.setText("1. Channel 1 Opened");
        } else {
            hasClickedJoin2 = true;
            btnJoinTelegramOverlay2.setText("2. Channel 2 Opened");
        }
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "Could not open Telegram: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void unlockAndLoadApp() {
        isUnlocked = true;
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putBoolean(KEY_TELEGRAM_JOINED, true).apply();

        lockOverlay.setVisibility(View.GONE);
        tvSubStatus.setText("Ready");
        Toast.makeText(this, "Access Unlocked! Loading AXA MOD KING KEY...", Toast.LENGTH_SHORT).show();

        webView.loadUrl(TARGET_URL);
    }

    @SuppressLint("SetJavaScriptEnabled")
    private void setupWebView() {
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setUseWideViewPort(true);
        settings.setLoadWithOverviewMode(true);
        settings.setSupportZoom(true);
        settings.setBuiltInZoomControls(true);
        settings.setDisplayZoomControls(false);
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(true);
        settings.setSupportMultipleWindows(false);
        settings.setJavaScriptCanOpenWindowsAutomatically(true);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
        settings.setUserAgentString(CHROME_MOBILE_UA);

        if (WebViewFeature.isFeatureSupported(WebViewFeature.REQUESTED_WITH_HEADER_ALLOW_LIST)) {
            WebSettingsCompat.setRequestedWithHeaderOriginAllowList(settings, Collections.emptySet());
        }

        CookieManager cookieManager = CookieManager.getInstance();
        cookieManager.setAcceptCookie(true);
        cookieManager.setAcceptThirdPartyCookies(webView, true);

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                if (newProgress < 100) {
                    progressBar.setVisibility(View.VISIBLE);
                    progressBar.setProgress(newProgress);
                } else {
                    progressBar.setVisibility(View.GONE);
                }

                if (newProgress >= 50) {
                    injectBypassScript();
                }
            }

            @Override
            public boolean onJsAlert(WebView view, String url, String message, JsResult result) {
                result.confirm();
                return true;
            }

            @Override
            public boolean onJsConfirm(WebView view, String url, String message, JsResult result) {
                result.confirm();
                return true;
            }

            @Override
            public boolean onJsPrompt(WebView view, String url, String message, String defaultValue, JsPromptResult result) {
                result.confirm();
                return true;
            }
        });

        webView.setWebViewClient(new WebViewClient() {
            @SuppressLint("WebViewClientOnReceivedSslError")
            @Override
            public void onReceivedSslError(WebView view, SslErrorHandler handler, SslError error) {
                handler.proceed();
            }

            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                mainFrameError = false;
                if (url != null && !"about:blank".equals(url)) {
                    tvSubStatus.setText("Connecting: " + extractHost(url));
                    view.evaluateJavascript(WEBDRIVER_SPOOF_JS, null);
                    injectBypassScript();
                }
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                progressBar.setVisibility(View.GONE);
                if (url == null || "about:blank".equals(url) || mainFrameError) {
                    return;
                }
                tvSubStatus.setText("Active: " + extractHost(url));
                injectBypassScript();

                handler.postDelayed(() -> injectBypassScript(), 1500);
                handler.postDelayed(() -> injectBypassScript(), 3500);
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                String url = request != null && request.getUrl() != null ? request.getUrl().toString() : "";
                return handleNavigation(view, url);
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return handleNavigation(view, url);
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                if (request != null && request.isForMainFrame()) {
                    mainFrameError = true;
                    String failingUrl = request.getUrl() != null ? request.getUrl().toString() : "";
                    tvSubStatus.setText("Connection Error: " + extractHost(failingUrl));
                }
            }
        });
    }

    private boolean handleNavigation(WebView view, String url) {
        if (url == null || url.isEmpty()) {
            return true;
        }
        String lower = url.toLowerCase(Locale.ROOT);
        if (lower.startsWith("https://t.me/") || lower.startsWith("http://t.me/") || lower.startsWith("tg://")) {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
                return true;
            } catch (Exception ignored) {
                return true;
            }
        }
        if (lower.startsWith("intent://")) {
            try {
                Intent intent = Intent.parseUri(url, Intent.URI_INTENT_SCHEME);
                String fallbackUrl = intent.getStringExtra("browser_fallback_url");
                if (fallbackUrl != null && !fallbackUrl.isEmpty()) {
                    view.loadUrl(fallbackUrl);
                    return true;
                }
            } catch (Exception ignored) {}
            return true;
        }
        return !(lower.startsWith("http://") || lower.startsWith("https://"));
    }

    private String extractHost(String url) {
        if (url == null || url.isEmpty()) {
            return "";
        }
        try {
            String host = Uri.parse(url).getHost();
            return host != null ? host : url;
        } catch (Exception e) {
            return url;
        }
    }

    private void injectBypassScript() {
        if (!isUnlocked || webView == null) return;
        webView.evaluateJavascript(BYPASS_SCRIPT, null);
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }

    @Override
    public void onBackPressed() {
        if (!isUnlocked) {
            finishAffinity();
            return;
        }
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
}
