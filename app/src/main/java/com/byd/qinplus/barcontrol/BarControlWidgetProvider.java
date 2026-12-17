package com.byd.qinplus.barcontrol;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;
import android.widget.Toast;

/**
 * 车机桌面小组件：无需打开 App，在车机桌面直接一键隐藏/显示顶部状态栏和底部导航栏。
 */
public class BarControlWidgetProvider extends AppWidgetProvider {

    public static final String ACTION_TOGGLE_STATUS =
            "com.byd.qinplus.barcontrol.ACTION_TOGGLE_STATUS";
    public static final String ACTION_TOGGLE_NAV =
            "com.byd.qinplus.barcontrol.ACTION_TOGGLE_NAV";
    public static final String ACTION_SHOW_ALL =
            "com.byd.qinplus.barcontrol.ACTION_SHOW_ALL";

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        for (int appWidgetId : appWidgetIds) {
            updateSingleWidget(context, appWidgetManager, appWidgetId);
        }
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        String action = intent.getAction();
        if (action == null) {
            return;
        }

        if (ACTION_TOGGLE_STATUS.equals(action)
                || ACTION_TOGGLE_NAV.equals(action)
                || ACTION_SHOW_ALL.equals(action)) {
            if (!BarPolicyManager.hasPermission(context)) {
                Toast.makeText(context, "请先打开 App 完成一次性 ADB 授权", Toast.LENGTH_LONG).show();
                Intent openIntent = new Intent(context, MainActivity.class);
                openIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(openIntent);
                return;
            }

            if (ACTION_TOGGLE_STATUS.equals(action)) {
                BarPolicyManager.toggleStatusBar(context);
            } else if (ACTION_TOGGLE_NAV.equals(action)) {
                BarPolicyManager.toggleNavigationBar(context);
            } else {
                BarPolicyManager.showAll(context);
            }
            refreshAllWidgets(context);
        }
    }

    public static void refreshAllWidgets(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        ComponentName component = new ComponentName(context, BarControlWidgetProvider.class);
        int[] ids = manager.getAppWidgetIds(component);
        if (ids != null && ids.length > 0) {
            for (int id : ids) {
                updateSingleWidget(context, manager, id);
            }
        }
    }

    private static void updateSingleWidget(
            Context context, AppWidgetManager manager, int appWidgetId) {
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_bar_control);
        BarPolicyManager.BarState state = BarPolicyManager.getCurrentState(context);

        views.setTextViewText(
                R.id.widget_btn_status,
                state.statusHidden ? "顶部栏：已隐藏" : "隐藏顶部栏");
        views.setInt(
                R.id.widget_btn_status,
                "setBackgroundResource",
                state.statusHidden ? R.drawable.bg_btn_active : R.drawable.bg_btn_inactive);

        views.setTextViewText(
                R.id.widget_btn_nav,
                state.navHidden ? "底部栏：已隐藏" : "隐藏底部栏");
        views.setInt(
                R.id.widget_btn_nav,
                "setBackgroundResource",
                state.navHidden ? R.drawable.bg_btn_active : R.drawable.bg_btn_inactive);

        views.setOnClickPendingIntent(
                R.id.widget_btn_status, createActionPendingIntent(context, ACTION_TOGGLE_STATUS, 101));
        views.setOnClickPendingIntent(
                R.id.widget_btn_nav, createActionPendingIntent(context, ACTION_TOGGLE_NAV, 102));
        views.setOnClickPendingIntent(
                R.id.widget_btn_show_all, createActionPendingIntent(context, ACTION_SHOW_ALL, 103));

        manager.updateAppWidget(appWidgetId, views);
    }

    private static PendingIntent createActionPendingIntent(
            Context context, String action, int requestCode) {
        Intent intent = new Intent(context, BarControlWidgetProvider.class);
        intent.setAction(action);
        return PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }
}
