package com.cl0udly.tvbrowser;

import android.annotation.SuppressLint;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private static final String HOME_URL = "https://www.google.com/";
    private static final String DESKTOP_UA =
            "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36";
    private static final String SEARCH_PREFIX = "https://www.google.com/search?q=";

    private WebView webView;
    private EditText urlInput;
    private ProgressBar progress;
    private Button btnMode;
    private boolean desktopMode = true;
    private String mobileUa;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        webView = findViewById(R.id.webView);
        urlInput = findViewById(R.id.urlInput);
        progress = findViewById(R.id.progress);
        btnMode = findViewById(R.id.btnMode);
        Button btnBack = findViewById(R.id.btnBack);
        Button btnForward = findViewById(R.id.btnForward);
        Button btnReload = findViewById(R.id.btnReload);
        Button btnHome = findViewById(R.id.btnHome);
        Button btnGo = findViewById(R.id.btnGo);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setLoadsImagesAutomatically(true);
        settings.setUseWideViewPort(true);
        settings.setLoadWithOverviewMode(true);
        settings.setSupportZoom(true);
        settings.setBuiltInZoomControls(true);
        settings.setDisplayZoomControls(false);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(true);
        settings.setJavaScriptCanOpenWindowsAutomatically(false);
        settings.setSupportMultipleWindows(false);
        if (settings.getUserAgentString() != null) {
            mobileUa = settings.getUserAgentString();
        } else {
            mobileUa = DESKTOP_UA;
        }
        applyMode();

        CookieManager.getInstance().setAcceptCookie(true);
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                String scheme = uri.getScheme();
                if ("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme)) {
                    return false;
                }
                return true;
            }

            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                progress.setVisibility(View.VISIBLE);
                urlInput.setText(url);
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                progress.setVisibility(View.GONE);
                urlInput.setText(url);
            }
        });

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                progress.setProgress(newProgress);
                if (newProgress >= 100) {
                    progress.setVisibility(View.GONE);
                } else {
                    progress.setVisibility(View.VISIBLE);
                }
            }
        });

        btnBack.setOnClickListener(v -> {
            if (webView.canGoBack()) webView.goBack();
        });
        btnForward.setOnClickListener(v -> {
            if (webView.canGoForward()) webView.goForward();
        });
        btnReload.setOnClickListener(v -> webView.reload());
        btnHome.setOnClickListener(v -> loadUrlFromInput(HOME_URL));
        btnGo.setOnClickListener(v -> loadUrlFromInput(urlInput.getText().toString()));
        btnMode.setOnClickListener(v -> {
            desktopMode = !desktopMode;
            applyMode();
            webView.reload();
            Toast.makeText(this, desktopMode ? R.string.desktop_mode : R.string.mobile_mode, Toast.LENGTH_SHORT).show();
        });

        urlInput.setOnEditorActionListener((TextView v, int actionId, KeyEvent event) -> {
            if (actionId == EditorInfo.IME_ACTION_GO || actionId == EditorInfo.IME_ACTION_DONE ||
                    (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER && event.getAction() == KeyEvent.ACTION_DOWN)) {
                loadUrlFromInput(urlInput.getText().toString());
                return true;
            }
            return false;
        });

        String start = HOME_URL;
        Uri data = getIntent() != null ? getIntent().getData() : null;
        if (data != null) {
            start = data.toString();
        }
        loadUrlFromInput(start);
        webView.requestFocus();
    }

    private void applyMode() {
        WebSettings settings = webView.getSettings();
        if (desktopMode) {
            settings.setUserAgentString(DESKTOP_UA);
            settings.setUseWideViewPort(true);
            settings.setLoadWithOverviewMode(true);
            btnMode.setText(R.string.desktop_mode);
        } else {
            settings.setUserAgentString(mobileUa);
            settings.setUseWideViewPort(true);
            settings.setLoadWithOverviewMode(true);
            btnMode.setText(R.string.mobile_mode);
        }
    }

    private void loadUrlFromInput(String input) {
        String url = normalizeUrl(input);
        urlInput.setText(url);
        webView.loadUrl(url);
    }

    private String normalizeUrl(String input) {
        String t = input == null ? "" : input.trim();
        if (t.isEmpty()) return HOME_URL;
        if (t.startsWith("http://") || t.startsWith("https://")) return t;
        if (t.contains(".") && !t.contains(" ")) {
            return "https://" + t;
        }
        return SEARCH_PREFIX + Uri.encode(t);
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            if (webView.canGoBack()) {
                webView.goBack();
                return true;
            }
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override
    protected void onDestroy() {
        if (webView != null) {
            webView.stopLoading();
            webView.destroy();
        }
        super.onDestroy();
    }
}
