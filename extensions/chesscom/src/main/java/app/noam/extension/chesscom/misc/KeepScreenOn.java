package app.noam.extension.chesscom.misc;

import android.app.Activity;
import android.view.Window;
import android.view.WindowManager;

import app.noam.extension.chesscom.Features;
import app.noam.extension.chesscom.Utils;

/** Keeps the screen awake whenever Chess.com is open in the foreground. */
public final class KeepScreenOn {
    private KeepScreenOn() {}

    public static boolean enabled() {
        return Features.keepScreenOnPatched() && Features.isEnabled(Features.KEEP_SCREEN_ON);
    }

    public static void setEnabled(boolean on) {
        Features.setEnabled(Features.KEEP_SCREEN_ON, on);
        apply(Utils.topActivity());
    }

    public static void apply(Activity activity) {
        if (activity == null || !Features.keepScreenOnPatched()) return;
        Window window = activity.getWindow();
        if (window == null) return;
        if (enabled()) window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        else window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    }
}
