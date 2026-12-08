package local.adbswitch;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.widget.Toast;

final class WirelessDebugging {
    static final String SETTING = "adb_wifi_enabled";
    static final String GRANT_COMMAND = "adb shell pm grant local.adbswitch android.permission.WRITE_SECURE_SETTINGS";
    private static final long CHECK_AFTER_MS = 1500;

    private WirelessDebugging() {
    }

    static Uri settingUri() {
        return Settings.Global.getUriFor(SETTING);
    }

    static boolean isOn(Context context) {
        return Settings.Global.getInt(context.getContentResolver(), SETTING, 0) == 1;
    }

    static boolean mayChange(Context context) {
        return context.checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS) == PackageManager.PERMISSION_GRANTED;
    }

    static void turn(Context context, boolean on) {
        Context app = context.getApplicationContext();
        if (!mayChange(app)) {
            Toast.makeText(app, "One-time setup needed:\n" + GRANT_COMMAND, Toast.LENGTH_LONG).show();
            return;
        }
        Settings.Global.putInt(app.getContentResolver(), SETTING, on ? 1 : 0);
        SwitchWidget.redrawAll(app);
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            SwitchWidget.redrawAll(app);
            if (on && !isOn(app)) {
                Toast.makeText(app, "Wireless debugging did not turn on. Is Wi-Fi connected?", Toast.LENGTH_LONG).show();
            }
        }, CHECK_AFTER_MS);
    }
}
