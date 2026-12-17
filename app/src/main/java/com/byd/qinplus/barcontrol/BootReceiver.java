package com.byd.qinplus.barcontrol;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/**
 * 车机重启后自动恢复上次隐藏状态（仅当用户开启对应开关时生效）。
 */
public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            BarPolicyManager.restoreSavedStateIfEnabled(context);
        }
    }
}
