package com.example.whackamole;

import android.app.Activity;
import android.os.Build;
import android.view.View;

/** Keeps the XML content clear of system bars, including Android 15 edge-to-edge. */
final class ScreenInsets {
    private ScreenInsets() { }

    static void apply(Activity activity) {
        if (Build.VERSION.SDK_INT >= 30) {
            activity.getWindow().setDecorFitsSystemWindows(false);
        }
        View root = activity.findViewById(R.id.root);
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            view.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                    insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
            return insets;
        });
        root.requestApplyInsets();
    }
}
