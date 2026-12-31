package com.flashvpn.app;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.JavascriptInterface;
import android.net.VpnService;
import android.content.Intent;

public class MainActivity extends Activity {

    private WebView webView;
    private static final int VPN_REQUEST = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        webView = new WebView(this);
        webView.getSettings().setJavaScriptEnabled(true);
        webView.setWebViewClient(new WebViewClient());

        webView.addJavascriptInterface(
            new Object() {
                @JavascriptInterface
                public void connect() {
                    runOnUiThread(() -> {
                        Intent intent = VpnService.prepare(MainActivity.this);

                        if (intent != null) {
                            startActivityForResult(intent, VPN_REQUEST);
                        } else {
                            onActivityResult(
                                VPN_REQUEST, RESULT_OK, null
                            );
                        }
                    });
                }
            }, "AndroidVPN"
        );

        webView.loadUrl(
            "https://flashvpn2026.github.io/FLASH-VPN/"
        );

        setContentView(webView);
    }

    @Override
    protected void onActivityResult(
        int requestCode, int resultCode, Intent data
    ) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == VPN_REQUEST) {
            if (resultCode == RESULT_OK) {
                webView.evaluateJavascript(
                    "onVpnPermissionResult(true)", null
                );
            } else {
                webView.evaluateJavascript(
                    "onVpnPermissionResult(false)", null
                );
            }
        }
    }
}
