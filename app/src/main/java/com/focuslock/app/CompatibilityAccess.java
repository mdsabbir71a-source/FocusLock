package com.focuslock.app;

import android.content.ComponentName;
import android.content.Context;
import android.provider.Settings;
import android.accessibilityservice.AccessibilityServiceInfo;
import android.view.accessibility.AccessibilityManager;
import android.content.pm.ResolveInfo;

/** Read-only check for the user-approved compatibility service. */
public final class CompatibilityAccess {
    private CompatibilityAccess() {}

    public static boolean isEnabled(Context context) {
        ComponentName expected = new ComponentName(context, FocusAccessibilityService.class);
        String enabled = null;
        try {
            enabled = Settings.Secure.getString(context.getContentResolver(),
                    Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
        } catch (RuntimeException ignored) { /* Fall back to AccessibilityManager. */ }
        if (enabled != null) {
            for (String entry : enabled.split(":")) {
                ComponentName actual = ComponentName.unflattenFromString(entry);
                if (expected.equals(actual)) return true;
            }
        }
        // Some devices return a different component format or temporarily omit
        // the secure setting. Query the framework's enabled list as a fallback.
        AccessibilityManager manager = (AccessibilityManager)
                context.getSystemService(Context.ACCESSIBILITY_SERVICE);
        try {
          if (manager != null) {
            for (AccessibilityServiceInfo info : manager.getEnabledAccessibilityServiceList(
                    AccessibilityServiceInfo.FEEDBACK_ALL_MASK)) {
                ResolveInfo resolved = info.getResolveInfo();
                if (resolved != null && resolved.serviceInfo != null) {
                    ComponentName actual = new ComponentName(resolved.serviceInfo.packageName,
                            resolved.serviceInfo.name);
                    if (expected.equals(actual)) return true;
                }
            }
          }
        } catch (RuntimeException ignored) { /* Report unavailable when Android cannot be queried. */ }
        return false;
    }

    /** Opens Android's stable, system-owned Accessibility settings screen. */
    public static void openSettings(Context context) {
        context.startActivity(new android.content.Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
    }
}
