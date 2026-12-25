package com.nabiltechverse.ntverse;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.*;
import android.widget.FrameLayout;
import android.widget.ProgressBar;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.graphics.Color;
import android.view.Gravity;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

public class MainActivity extends Activity {
    private static final String HOST = "nabiltechverse.blogspot.com";
    private static final String HOME = "https://" + HOST + "/";
    private static final String OFFLINE = "file:///android_asset/offline.html";
    private WebView web;
    private SwipeRefreshLayout swipe;
    private ProgressBar bar;
    private TextView splash;
    // Turns off GPU-heavy effects inside the app only
    private static final String LITE = "(function(){var s=document.createElement('style');"
        + "s.textContent='*{backdrop-filter:none!important;-webkit-backdrop-filter:none!important;"
        + "background-attachment:scroll!important;scroll-behavior:auto!important}';"
        + "document.head.appendChild(s)})()";

    private void addTab(LinearLayout nav, String label, Runnable action) {
        TextView t = new TextView(this);
        t.setText(label);
        t.setTextColor(Color.parseColor("#e6edf3"));
        t.setTextSize(13);
        t.setGravity(Gravity.CENTER);
        t.setBackgroundResource(android.R.drawable.list_selector_background);
        t.setOnClickListener(v -> action.run());
        nav.addView(t, new LinearLayout.LayoutParams(0, -1, 1));
    }

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        FrameLayout root = new FrameLayout(this);
        swipe = new SwipeRefreshLayout(this);
        web = new WebView(this);
        bar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        swipe.addView(web);
        root.addView(swipe);
        root.addView(bar, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 12));
        splash = new TextView(this);
        splash.setText("NTverse\n$ loading...");
        splash.setTextSize(24);
        splash.setTypeface(android.graphics.Typeface.MONOSPACE);
        splash.setTextColor(Color.parseColor("#22c55e"));
        splash.setBackgroundColor(Color.parseColor("#0b0f14"));
        splash.setGravity(Gravity.CENTER);
        root.addView(splash);

        float dp = getResources().getDisplayMetrics().density;
        LinearLayout nav = new LinearLayout(this);
        nav.setBackgroundColor(Color.parseColor("#0b0f14"));
        addTab(nav, "\u2302\nHome", () -> web.loadUrl(HOME));
        addTab(nav, "\u2692\nTools", () -> web.loadUrl(HOME + "p/security-tools.html"));
        addTab(nav, "\u21bb\nReload", () -> {
            if (OFFLINE.equals(web.getUrl())) web.loadUrl(HOME);
            else web.reload();
        });
        addTab(nav, "\u2197\nShare", () -> {
            Intent i = new Intent(Intent.ACTION_SEND).setType("text/plain");
            i.putExtra(Intent.EXTRA_TEXT, OFFLINE.equals(web.getUrl()) ? HOME : web.getUrl());
            startActivity(Intent.createChooser(i, "Share"));
        });
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.addView(root, new LinearLayout.LayoutParams(-1, 0, 1));
        page.addView(nav, new LinearLayout.LayoutParams(-1, (int) (58 * dp)));
        setContentView(page);
        web.setOverScrollMode(View.OVER_SCROLL_NEVER);
        web.setBackgroundColor(Color.parseColor("#0b0f14"));

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);

        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                Uri u = r.getUrl();
                if (!r.isForMainFrame() || HOST.equals(u.getHost())) return false;
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, u));
                } catch (ActivityNotFoundException ignored) { }
                return true;
            }

            @Override
            public void onPageFinished(WebView v, String url) {
                v.evaluateJavascript(LITE, null);
                splash.setVisibility(View.GONE);
            }

            @Override
            public void onReceivedError(WebView v, WebResourceRequest r, WebResourceError e) {
                if (r.isForMainFrame()) v.loadUrl(OFFLINE);
            }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView v, int p) {
                bar.setProgress(p);
                if (p >= 80) splash.setVisibility(View.GONE);
                bar.setVisibility(p < 100 ? View.VISIBLE : View.GONE);
                if (p == 100) swipe.setRefreshing(false);
            }
        });
        swipe.setOnRefreshListener(() -> {
            if (OFFLINE.equals(web.getUrl())) web.loadUrl(HOME);
            else web.reload();
        });

        if (state == null || web.restoreState(state) == null) web.loadUrl(HOME);
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        web.saveState(out);
    }

    @Override
    public void onBackPressed() {
        if (web.canGoBack() && !OFFLINE.equals(web.getUrl())) web.goBack();
        else super.onBackPressed();
    }
}
