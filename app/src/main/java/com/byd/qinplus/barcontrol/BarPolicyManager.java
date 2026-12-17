package com.byd.qinplus.barcontrol;

import android.Manifest;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.provider.Settings;

/**
 * 比亚迪秦 PLUS DM-i (2021款 DiLink 3.0 / Android 10)
 * 顶部状态栏与底部导航栏独立控制核心类。
 *
 * 原理：通过 Settings.Global 中的 policy_control 实现免 Root 全局沉浸控制：
 * - 仅隐藏顶部状态栏：immersive.status=*
 * - 仅隐藏底部导航栏：immersive.navigation=*
 * - 同时隐藏状态栏与导航栏：immersive.full=*
 * - 全部恢复显示：空字符串（清空规则）
 */
public final class BarPolicyManager {

    private static final String KEY_POLICY_CONTROL = "policy_control";
    private static final String PREFS_NAME = "bar_control_prefs";
    private static final String PREF_STATUS_HIDDEN = "status_hidden";
    private static final String PREF_NAV_HIDDEN = "nav_hidden";
    private static final String PREF_RESTORE_ON_BOOT = "restore_on_boot";

    private BarPolicyManager() {
    }

    public static final class BarState {
        public final boolean statusHidden;
        public final boolean navHidden;

        public BarState(boolean statusHidden, boolean navHidden) {
            this.statusHidden = statusHidden;
            this.navHidden = navHidden;
        }
    }

    public static boolean hasPermission(Context context) {
        return context.checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS)
                == PackageManager.PERMISSION_GRANTED;
    }

    public static String getAdbGrantCommand(Context context) {
        return "adb shell pm grant " + context.getPackageName()
                + " android.permission.WRITE_SECURE_SETTINGS";
    }

    public static BarState getCurrentState(Context context) {
        String raw = Settings.Global.getString(
                context.getContentResolver(), KEY_POLICY_CONTROL);
        if (raw == null || raw.trim().isEmpty() || "null".equalsIgnoreCase(raw.trim())) {
            return new BarState(false, false);
        }

        boolean statusHidden = false;
        boolean navHidden = false;

        String[] parts = raw.split(":");
        for (String part : parts) {
            String trimmed = part.trim();
            if ("immersive.full=*".equals(trimmed)) {
                statusHidden = true;
                navHidden = true;
            } else if ("immersive.status=*".equals(trimmed)) {
                statusHidden = true;
            } else if ("immersive.navigation=*".equals(trimmed)) {
                navHidden = true;
            }
        }
        return new BarState(statusHidden, navHidden);
    }

    public static boolean applyState(Context context, boolean hideStatus, boolean hideNav) {
        if (!hasPermission(context)) {
            return false;
        }

        final String policyValue;
        if (hideStatus && hideNav) {
            policyValue = "immersive.full=*";
        } else if (hideStatus) {
            policyValue = "immersive.status=*";
        } else if (hideNav) {
            policyValue = "immersive.navigation=*";
        } else {
            policyValue = "";
        }

        try {
            Settings.Global.putString(
                    context.getContentResolver(), KEY_POLICY_CONTROL, policyValue);
            saveLastState(context, hideStatus, hideNav);
            BarControlWidgetProvider.refreshAllWidgets(context);
            return true;
        } catch (SecurityException e) {
            return false;
        }
    }

    public static boolean toggleStatusBar(Context context) {
        BarState current = getCurrentState(context);
        return applyState(context, !current.statusHidden, current.navHidden);
    }

    public static boolean toggleNavigationBar(Context context) {
        BarState current = getCurrentState(context);
        return applyState(context, current.statusHidden, !current.navHidden);
    }

    public static boolean hideAll(Context context) {
        return applyState(context, true, true);
    }

    public static boolean showAll(Context context) {
        return applyState(context, false, false);
    }

    public static boolean isRestoreOnBootEnabled(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getBoolean(PREF_RESTORE_ON_BOOT, false);
    }

    public static void setRestoreOnBootEnabled(Context context, boolean enabled) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putBoolean(PREF_RESTORE_ON_BOOT, enabled).apply();
    }

    public static void restoreSavedStateIfEnabled(Context context) {
        if (!isRestoreOnBootEnabled(context) || !hasPermission(context)) {
            return;
        }
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        boolean hideStatus = prefs.getBoolean(PREF_STATUS_HIDDEN, false);
        boolean hideNav = prefs.getBoolean(PREF_NAV_HIDDEN, false);
        applyState(context, hideStatus, hideNav);
    }

    private static void saveLastState(Context context, boolean hideStatus, boolean hideNav) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit()
                .putBoolean(PREF_STATUS_HIDDEN, hideStatus)
                .putBoolean(PREF_NAV_HIDDEN, hideNav)
                .apply();
    }
}
