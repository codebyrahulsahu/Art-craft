package com.artcraft.photocraft;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.util.Base64;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import java.io.OutputStream;

public class MainActivity extends Activity {
    private static final int REQUEST_OPEN_IMAGE = 4101;
    private static final int REQUEST_SAVE_IMAGE = 4102;
    private static final String START_PAGE = "file:///android_asset/index.html";

    private WebView webView;
    private ValueCallback<Uri[]> pendingFileChooser;
    private String pendingPngBase64;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Window window = getWindow();
        window.setStatusBarColor(Color.rgb(20, 22, 26));
        window.setNavigationBarColor(Color.rgb(20, 22, 26));
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.getDecorView().setSystemUiVisibility(0);

        webView = new WebView(this);
        webView.setBackgroundColor(Color.rgb(20, 22, 26));
        webView.setLayerType(View.LAYER_TYPE_HARDWARE, null);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(true);
        settings.setSupportZoom(false);
        settings.setBuiltInZoomControls(false);
        settings.setDisplayZoomControls(false);
        settings.setMediaPlaybackRequiresUserGesture(true);

        // This bridge is only exposed to the bundled, trusted editor page in assets.
        webView.addJavascriptInterface(new PhotoCraftBridge(), "PhotoCraftAndroid");
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                // Keep this standalone editor offline and inside its one bundled page.
                return !START_PAGE.equals(request.getUrl().toString());
            }
        });
        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> filePathCallback,
                                             FileChooserParams fileChooserParams) {
                if (pendingFileChooser != null) pendingFileChooser.onReceiveValue(null);
                pendingFileChooser = filePathCallback;
                Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("image/*");
                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                try {
                    startActivityForResult(intent, REQUEST_OPEN_IMAGE);
                    return true;
                } catch (Exception error) {
                    if (pendingFileChooser != null) pendingFileChooser.onReceiveValue(null);
                    pendingFileChooser = null;
                    Toast.makeText(MainActivity.this, "No file picker is available on this device.", Toast.LENGTH_LONG).show();
                    return false;
                }
            }
        });

        setContentView(webView);
        webView.loadUrl(START_PAGE);
    }

    private final class PhotoCraftBridge {
        @JavascriptInterface
        public void savePng(String base64Png) {
            if (base64Png == null || base64Png.isEmpty()) {
                runOnUiThread(() -> Toast.makeText(MainActivity.this, "Nothing to export yet.", Toast.LENGTH_SHORT).show());
                return;
            }
            runOnUiThread(() -> {
                pendingPngBase64 = base64Png;
                Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("image/png");
                intent.putExtra(Intent.EXTRA_TITLE, "PhotoCraft-edit.png");
                try {
                    startActivityForResult(intent, REQUEST_SAVE_IMAGE);
                } catch (Exception error) {
                    pendingPngBase64 = null;
                    Toast.makeText(MainActivity.this, "No save location is available.", Toast.LENGTH_LONG).show();
                }
            });
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_OPEN_IMAGE) {
            if (pendingFileChooser != null) {
                Uri[] results = null;
                if (resultCode == RESULT_OK && data != null && data.getData() != null) {
                    results = new Uri[]{data.getData()};
                }
                pendingFileChooser.onReceiveValue(results);
                pendingFileChooser = null;
            }
            return;
        }

        if (requestCode == REQUEST_SAVE_IMAGE) {
            if (resultCode != RESULT_OK || data == null || data.getData() == null) {
                pendingPngBase64 = null;
                return;
            }
            writePng(data.getData());
        }
    }

    private void writePng(Uri destination) {
        String imageData = pendingPngBase64;
        pendingPngBase64 = null;
        if (imageData == null) return;
        try (OutputStream output = getContentResolver().openOutputStream(destination, "w")) {
            if (output == null) throw new IllegalStateException("Could not open the selected file.");
            byte[] png = Base64.decode(imageData, Base64.DEFAULT);
            output.write(png);
            output.flush();
            Toast.makeText(this, "PNG exported successfully.", Toast.LENGTH_LONG).show();
        } catch (Exception error) {
            Toast.makeText(this, "Could not save the PNG. Please choose another location.", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onDestroy() {
        if (pendingFileChooser != null) {
            pendingFileChooser.onReceiveValue(null);
            pendingFileChooser = null;
        }
        if (webView != null) {
            webView.removeJavascriptInterface("PhotoCraftAndroid");
            webView.destroy();
            webView = null;
        }
        super.onDestroy();
    }
}
