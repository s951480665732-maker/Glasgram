package app.glasgram.android;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.ComponentName;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

/**
 * Standalone pure-Glasgram Android Activity backed by libglasgram_core.so (Rust).
 * Zero upstream client forks or third-party dependencies.
 */
public class MainActivity extends Activity {
    private static final String PREFS_NAME = "glasgram_prefs";
    private static final String KEY_STYLE = "style";
    private static final String KEY_ICON = "icon";

    private static final String[] ICON_IDS = new String[] {
        "tg_classic",
        "aero_red", "aero_blue", "aero_green", "aero_yellow",
        "aero_pink", "aero_purple", "aero_orange", "aero_teal",
        "lg3_ice", "lg3_obsidian", "lg3_aurora", "lg3_prism",
        "md3_lavender", "md3_ocean", "md3_sage", "md3_coral"
    };

    private WebView webView;
    private SharedPreferences prefs;

    @SuppressLint({"SetJavaScriptEnabled", "AddJavascriptInterface"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        applySystemBarColors(prefs.getString(KEY_STYLE, "frutiger_aero"));

        webView = new WebView(this);
        webView.setBackgroundColor(Color.parseColor("#D9FFEE"));

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(false);
        settings.setAllowFileAccessFromFileURLs(false);
        settings.setAllowUniversalAccessFromFileURLs(false);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setBuiltInZoomControls(false);
        settings.setDisplayZoomControls(false);

        webView.setWebChromeClient(new WebChromeClient());
        webView.setWebViewClient(new WebViewClient());
        webView.addJavascriptInterface(new Bridge(), "GlasgramAndroid");

        setContentView(webView);
        webView.loadUrl("file:///android_asset/ui/index.html");
    }

    @Override
    @SuppressWarnings("deprecation")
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
            webView.removeJavascriptInterface("GlasgramAndroid");
            webView.destroy();
            webView = null;
        }
        super.onDestroy();
    }

    @SuppressWarnings("deprecation")
    private void applySystemBarColors(String styleId) {
        Window window = getWindow();
        if (window == null) return;
        int color;
        boolean lightBars;
        if ("liquid_glass_3".equals(styleId)) {
            color = Color.parseColor("#0B1224");
            lightBars = false;
        } else if ("material_3".equals(styleId)) {
            color = Color.parseColor("#F3EDFF");
            lightBars = true;
        } else {
            color = Color.parseColor("#D9FFEE");
            lightBars = true;
        }
        window.setStatusBarColor(color);
        window.setNavigationBarColor(color);
        View decor = window.getDecorView();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && decor != null) {
            int flags = decor.getSystemUiVisibility();
            if (lightBars) {
                flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            } else {
                flags &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            }
            decor.setSystemUiVisibility(flags);
        }
    }

    private void switchLauncherIcon(String targetIconId) {
        boolean valid = false;
        for (String id : ICON_IDS) {
            if (id.equals(targetIconId)) {
                valid = true;
                break;
            }
        }
        if (!valid) return;

        PackageManager pm = getPackageManager();
        String pkg = getPackageName();
        // Enable target first so Android never leaves the app without a launcher icon
        pm.setComponentEnabledSetting(
            new ComponentName(pkg, pkg + ".alias." + targetIconId),
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
            PackageManager.DONT_KILL_APP
        );
        for (String id : ICON_IDS) {
            if (id.equals(targetIconId)) continue;
            pm.setComponentEnabledSetting(
                new ComponentName(pkg, pkg + ".alias." + id),
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                PackageManager.DONT_KILL_APP
            );
        }
    }

    private final class Bridge {
        @JavascriptInterface
        public boolean isNativeCoreLoaded() {
            return GlasgramNative.isLoaded();
        }

        @JavascriptInterface
        public String getVersion() {
            return GlasgramNative.version();
        }

        @JavascriptInterface
        public String getStyle() {
            return prefs.getString(KEY_STYLE, "frutiger_aero");
        }

        @JavascriptInterface
        public String getIcon() {
            return prefs.getString(KEY_ICON, "aero_blue");
        }

        @JavascriptInterface
        public void setStyle(final String styleId) {
            if (styleId == null || styleId.isEmpty()) return;
            prefs.edit().putString(KEY_STYLE, styleId).apply();
            runOnUiThread(() -> applySystemBarColors(styleId));
        }

        @JavascriptInterface
        public void setLauncherIcon(final String iconId) {
            if (iconId == null || iconId.isEmpty()) return;
            prefs.edit().putString(KEY_ICON, iconId).apply();
            runOnUiThread(() -> {
                try {
                    switchLauncherIcon(iconId);
                    Toast.makeText(MainActivity.this, "Значок обновлён: " + iconId, Toast.LENGTH_SHORT).show();
                } catch (Throwable t) {
                    Toast.makeText(MainActivity.this, "Ошибка смены значка", Toast.LENGTH_SHORT).show();
                }
            });
        }

        @JavascriptInterface
        public String transformText(String mode, String input) {
            return GlasgramNative.transformText(mode, input);
        }
    }
}
