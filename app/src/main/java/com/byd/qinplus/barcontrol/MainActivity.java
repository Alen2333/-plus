package com.byd.qinplus.barcontrol;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

    private TextView tvPermissionBadge;
    private LinearLayout layoutPermissionGuide;
    private TextView tvAdbCommand;
    private Button btnCopyAdb;
    private Button btnRecheckPermission;

    private TextView tvStatusState;
    private Button btnToggleStatus;
    private TextView tvNavState;
    private Button btnToggleNav;

    private Button btnHideAll;
    private Button btnShowAll;
    private Switch switchRestoreBoot;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bindViews();
        setupListeners();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshUi();
    }

    private void bindViews() {
        tvPermissionBadge = findViewById(R.id.tv_permission_badge);
        layoutPermissionGuide = findViewById(R.id.layout_permission_guide);
        tvAdbCommand = findViewById(R.id.tv_adb_command);
        btnCopyAdb = findViewById(R.id.btn_copy_adb);
        btnRecheckPermission = findViewById(R.id.btn_recheck_permission);

        tvStatusState = findViewById(R.id.tv_status_state);
        btnToggleStatus = findViewById(R.id.btn_toggle_status);
        tvNavState = findViewById(R.id.tv_nav_state);
        btnToggleNav = findViewById(R.id.btn_toggle_nav);

        btnHideAll = findViewById(R.id.btn_hide_all);
        btnShowAll = findViewById(R.id.btn_show_all);
        switchRestoreBoot = findViewById(R.id.switch_restore_boot);

        tvAdbCommand.setText(BarPolicyManager.getAdbGrantCommand(this));
        switchRestoreBoot.setChecked(BarPolicyManager.isRestoreOnBootEnabled(this));
    }

    private void setupListeners() {
        btnCopyAdb.setOnClickListener(v -> {
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText(
                        "ADB Grant Command",
                        BarPolicyManager.getAdbGrantCommand(this)));
                Toast.makeText(this, "已复制授权命令", Toast.LENGTH_SHORT).show();
            }
        });

        btnRecheckPermission.setOnClickListener(v -> {
            refreshUi();
            if (BarPolicyManager.hasPermission(this)) {
                Toast.makeText(this, "授权成功，可以开始使用", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "尚未检测到权限，请先执行 ADB 授权命令", Toast.LENGTH_SHORT).show();
            }
        });

        btnToggleStatus.setOnClickListener(v -> {
            if (!ensurePermissionOrWarn()) {
                return;
            }
            if (BarPolicyManager.toggleStatusBar(this)) {
                refreshUi();
            }
        });

        btnToggleNav.setOnClickListener(v -> {
            if (!ensurePermissionOrWarn()) {
                return;
            }
            if (BarPolicyManager.toggleNavigationBar(this)) {
                refreshUi();
            }
        });

        btnHideAll.setOnClickListener(v -> {
            if (!ensurePermissionOrWarn()) {
                return;
            }
            if (BarPolicyManager.hideAll(this)) {
                refreshUi();
            }
        });

        btnShowAll.setOnClickListener(v -> {
            if (!ensurePermissionOrWarn()) {
                return;
            }
            if (BarPolicyManager.showAll(this)) {
                refreshUi();
            }
        });

        switchRestoreBoot.setOnCheckedChangeListener((buttonView, isChecked) ->
                BarPolicyManager.setRestoreOnBootEnabled(this, isChecked));
    }

    private boolean ensurePermissionOrWarn() {
        if (BarPolicyManager.hasPermission(this)) {
            return true;
        }
        Toast.makeText(this, "请先通过 ADB 授予 WRITE_SECURE_SETTINGS 权限", Toast.LENGTH_LONG).show();
        refreshUi();
        return false;
    }

    private void refreshUi() {
        boolean granted = BarPolicyManager.hasPermission(this);
        if (granted) {
            tvPermissionBadge.setText("权限状态：已授权");
            tvPermissionBadge.setTextColor(getColor(R.color.accent_green));
            layoutPermissionGuide.setVisibility(View.GONE);
        } else {
            tvPermissionBadge.setText("权限状态：未授权（需一次性 ADB 授权）");
            tvPermissionBadge.setTextColor(getColor(R.color.accent_orange));
            layoutPermissionGuide.setVisibility(View.VISIBLE);
        }

        BarPolicyManager.BarState state = BarPolicyManager.getCurrentState(this);

        if (state.statusHidden) {
            tvStatusState.setText("当前状态：已隐藏（顶部下拉可临时唤出）");
            tvStatusState.setTextColor(getColor(R.color.accent_blue));
            btnToggleStatus.setText("重新显示顶部状态栏");
            btnToggleStatus.setBackgroundResource(R.drawable.bg_btn_active);
        } else {
            tvStatusState.setText("当前状态：正常显示中");
            tvStatusState.setTextColor(getColor(R.color.text_secondary));
            btnToggleStatus.setText("一键隐藏顶部状态栏");
            btnToggleStatus.setBackgroundResource(R.drawable.bg_btn_inactive);
        }

        if (state.navHidden) {
            tvNavState.setText("当前状态：已隐藏（底部上滑可临时唤出）");
            tvNavState.setTextColor(getColor(R.color.accent_blue));
            btnToggleNav.setText("重新显示底部导航栏");
            btnToggleNav.setBackgroundResource(R.drawable.bg_btn_active);
        } else {
            tvNavState.setText("当前状态：正常显示中");
            tvNavState.setTextColor(getColor(R.color.text_secondary));
            btnToggleNav.setText("一键隐藏底部导航栏");
            btnToggleNav.setBackgroundResource(R.drawable.bg_btn_inactive);
        }
    }
}
