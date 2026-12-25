package com.pgc.portal;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;

import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.messaging.FirebaseMessaging;

import java.util.HashMap;
import java.util.Map;

public class MainActivity extends Activity {
    private static final String HOME_URL = "https://harmainshahid52-png.github.io/PGC/";
    private static final int NOTIFICATION_PERMISSION_CODE = 1001;

    private WebView webView;
    private View splashLayout;
    private ProgressBar loadingBar;
    private boolean firstResume = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        FrameLayout container = new FrameLayout(this);
        webView = new WebView(this);
        container.addView(webView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));

        LinearLayout splash = new LinearLayout(this);
        splash.setOrientation(LinearLayout.VERTICAL);
        splash.setGravity(Gravity.CENTER);
        splash.setPadding(40, 40, 40, 40);
        splash.setBackgroundColor(android.graphics.Color.WHITE);

        ImageView splashLogo = new ImageView(this);
        splashLogo.setImageResource(R.drawable.pgc_logo);
        splashLogo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        LinearLayout.LayoutParams logoParams = new LinearLayout.LayoutParams(dp(210), dp(210));
        logoParams.bottomMargin = dp(30);
        splash.addView(splashLogo, logoParams);

        loadingBar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        loadingBar.setMax(100);
        loadingBar.setProgress(0);
        loadingBar.setProgressTintList(android.content.res.ColorStateList.valueOf(
                android.graphics.Color.rgb(41, 38, 111)));
        loadingBar.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(
                android.graphics.Color.rgb(230, 230, 238)));
        splash.addView(loadingBar, new LinearLayout.LayoutParams(dp(230), dp(6)));

        container.addView(splash, new FrameLayout.LayoutParams(-1, -1, Gravity.CENTER));
        splashLayout = splash;
        setContentView(container);

        requestNotificationPermissionIfNeeded();
        fetchAndSaveFcmToken();

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setCacheMode(WebSettings.LOAD_NO_CACHE);
        settings.setLoadsImagesAutomatically(true);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        settings.setSupportZoom(false);

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int progress) {
                super.onProgressChanged(view, progress);
                if (loadingBar != null && splashLayout != null
                        && splashLayout.getVisibility() == View.VISIBLE) {
                    loadingBar.setProgress(progress);
                }
            }
        });

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                if ("https".equalsIgnoreCase(uri.getScheme())
                        && "harmainshahid52-png.github.io".equalsIgnoreCase(uri.getHost())) {
                    return false;
                }
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, uri));
                } catch (Exception ignored) {
                }
                return true;
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                if (loadingBar != null) loadingBar.setProgress(100);
                if (splashLayout != null) splashLayout.setVisibility(View.GONE);
            }
        });

        if (savedInstanceState != null) {
            webView.restoreState(savedInstanceState);
        } else {
            webView.loadUrl(HOME_URL);
        }
    }

    private void requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= 33) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        NOTIFICATION_PERMISSION_CODE
                );
            }
        }
    }

    private void fetchAndSaveFcmToken() {
        FirebaseMessaging.getInstance().getToken().addOnSuccessListener(token -> {
            try {
                Map<String, Object> values = new HashMap<>();
                values.put("token", token);
                values.put("updatedAt", System.currentTimeMillis());
                FirebaseDatabase.getInstance()
                        .getReference("pgc_tokens")
                        .child(token)
                        .setValue(values);
            } catch (Exception ignored) {
            }
        });
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (webView != null && !firstResume) {
            if (splashLayout != null) {
                splashLayout.setVisibility(View.VISIBLE);
                loadingBar.setProgress(0);
            }
            webView.clearCache(false);
            webView.reload();
        }
        firstResume = false;
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        if (webView != null) webView.saveState(outState);
        super.onSaveInstanceState(outState);
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) webView.goBack();
        else super.onBackPressed();
    }

    @Override
    protected void onDestroy() {
        if (webView != null) {
            webView.destroy();
            webView = null;
        }
        super.onDestroy();
    }
}
