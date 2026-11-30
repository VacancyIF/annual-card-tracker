package com.vacancyif.cardtracker;

import android.app.Activity;
import android.content.Intent; // 【修复】必须导入 Intent
import android.net.Uri;        // 【修复】必须导入 Uri
import android.webkit.WebResourceRequest; // 【修复】加上这个导入
import android.os.Bundle;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

public class MainActivity extends Activity {

    private WebView webView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        webView = new WebView(this);
        
        // 【优化】开启硬件加速，让图表和滑动更流畅
        webView.setLayerType(WebView.LAYER_TYPE_HARDWARE, null);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true); // 必须开启，否则 localStorage 无法保存数据
        settings.setAllowFileAccess(true);
        settings.setAllowFileAccessFromFileURLs(true);
        
        // 【修复】强制禁用缓存，确保每次更新 APK 后加载最新的 index.html
        settings.setCacheMode(WebSettings.LOAD_NO_CACHE); 

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                String url = request.getUrl().toString();
                // 如果网址是以 http 或 https 开头，说明是跳转下载（去 GitHub 下载 APK）
                if (url.startsWith("http://") || url.startsWith("https://")) {
                    try {
                        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                        view.getContext().startActivity(intent);
                        return true; // 拦截，交给系统浏览器处理
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
                return false; // 本地文件继续在 WebView 内加载
            }
        });

        // 【优化】在 url 后加上时间戳，彻底杜绝某些低端机型死认缓存的问题
        String url = "file:///android_asset/index.html?v=" + System.currentTimeMillis();
        webView.loadUrl(url);
        setContentView(webView);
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