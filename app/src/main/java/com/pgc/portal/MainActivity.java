package com.pgc.portal;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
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
import android.widget.TextView;

public class MainActivity extends Activity {
    private static final String HOME_URL = "https://harmainshahid52-png.github.io/PGC/";
    private WebView webView;
    private ImageView splashLogo;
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

        splashLogo = new ImageView(this);
        splashLogo.setImageResource(R.drawable.pgc_logo);
        splashLogo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        splashLogo.setBackgroundColor(android.graphics.Color.WHITE);
        LinearLayout splashLayout = new LinearLayout(this);
        splashLayout.setOrientation(LinearLayout.VERTICAL);
        splashLayout.setGravity(Gravity.CENTER);
        splashLayout.setPadding(40, 40, 40, 40);
        splashLayout.setBackgroundColor(android.graphics.Color.WHITE);
        LinearLayout.LayoutParams logoParams = new LinearLayout.LayoutParams(dp(210), dp(210));
        logoParams.bottomMargin = dp(30);
        splashLayout.addView(splashLogo, logoParams);
        ProgressBar loadingBar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        loadingBar.setMax(100);
        loadingBar.setProgress(0);
        loadingBar.setProgressTintList(android.content.res.ColorStateList.valueOf(android.graphics.Color.rgb(227, 61, 42)));
        loadingBar.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(android.graphics.Color.LTGRAY));
        splashLayout.addView(loadingBar, new LinearLayout.LayoutParams(dp(230), dp(6)));
        TextView loadingText = new TextView(this);
        loadingText.setText("Loading PGC... 0%");
        loadingText.setTextColor(android.graphics.Color.rgb(41, 38, 111));
        loadingText.setTextSize(14);
        loadingText.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(-2, -2);
        textParams.topMargin = dp(14);
        splashLayout.addView(loadingText, textParams);
        container.addView(splashLayout, new FrameLayout.LayoutParams(-1, -1, Gravity.CENTER));
        splashLogo.setTag(loadingBar);
        loadingText.setTag(loadingBar);
        splashLogo.setContentDescription("PGC loading screen");
        splashLayout.setTag(loadingText);
        setContentView(container);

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
                ProgressBar bar = (ProgressBar) splashLogo.getTag();
                TextView label = (TextView) splashLayout.getTag();
                if (bar != null) bar.setProgress(progress);
                if (label != null) label.setText("Loading PGC... " + progress + "%");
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
                    // Keep the app stable if no browser can open the external link.
                }
                return true;
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                if (splashLayout != null) {
                    splashLayout.setVisibility(View.GONE);
                }
            }

            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                super.onPageStarted(view, url, favicon);
            }
        });

        if (savedInstanceState != null) {
            webView.restoreState(savedInstanceState);
        } else {
            webView.loadUrl(HOME_URL);
        }
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (webView != null && !firstResume) {
            webView.clearCache(false);
            webView.reload();
        }
        firstResume = false;
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        if (webView != null) {
            webView.saveState(outState);
        }
        super.onSaveInstanceState(outState);
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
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
