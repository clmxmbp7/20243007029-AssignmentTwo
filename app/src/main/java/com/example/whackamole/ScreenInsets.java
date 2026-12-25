package com.example.whackamole;

import android.app.Activity;
import android.graphics.Insets;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.widget.FrameLayout;

/** Keeps the XML content clear of system bars, including Android 15 edge-to-edge. */
final class ScreenInsets {
    private ScreenInsets() { }

    static void apply(Activity activity) {
        if (Build.VERSION.SDK_INT >= 30) {
            activity.getWindow().setDecorFitsSystemWindows(false);
            WindowInsetsController controller = activity.getWindow().getInsetsController();
            if (controller != null) {
                controller.setSystemBarsAppearance(0,
                        WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                                | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS);
            }
        } else {
            activity.getWindow().getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
        }
        View root = activity.findViewById(R.id.root);
        FrameLayout content = activity.findViewById(android.R.id.content);
        View statusBackground = bar(activity, content, Gravity.TOP, R.color.purple);
        View navigationBackground = bar(activity, content, Gravity.BOTTOM, R.color.black);
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            int top;
            int navigationBottom;
            if (Build.VERSION.SDK_INT >= 30) {
                Insets bars = insets.getInsets(WindowInsets.Type.systemBars()
                        | WindowInsets.Type.displayCutout());
                int keyboardBottom = insets.getInsets(WindowInsets.Type.ime()).bottom;
                view.setPadding(bars.left, bars.top, bars.right,
                        Math.max(bars.bottom, keyboardBottom));
                top = bars.top;
                navigationBottom = insets.getInsets(WindowInsets.Type.navigationBars()).bottom;
            } else {
                top = insets.getSystemWindowInsetTop();
                navigationBottom = insets.getStableInsetBottom();
                view.setPadding(insets.getSystemWindowInsetLeft(), top,
                        insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
            }
            resizeBar(statusBackground, top);
            resizeBar(navigationBackground, navigationBottom);
            return insets;
        });
        root.requestApplyInsets();
    }

    private static View bar(Activity activity, FrameLayout content, int gravity, int color) {
        View bar = new View(activity);
        bar.setBackgroundColor(activity.getColor(color));
        bar.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        content.addView(bar, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, 0, gravity));
        return bar;
    }

    private static void resizeBar(View bar, int height) {
        if (bar.getLayoutParams().height != height) {
            bar.getLayoutParams().height = height;
            bar.requestLayout();
        }
    }
}
