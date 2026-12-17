# 秦 PLUS DM-i (2021款) 车机栏位控制 App

专为比亚迪秦 PLUS DM-i 2021款（DiLink 3.0 / Android 10）打造的轻量级车机工具，支持**分开一键隐藏/重新显示顶部状态栏和底部导航栏**，无需 Root。

## 核心功能

1. **顶部状态栏独立控制**：一键隐藏顶部状态栏（时间、信号、图标等），再次点击立即恢复显示；隐藏后从屏幕顶部下拉仍可临时唤出。
2. **底部导航栏独立控制**：一键隐藏底部导航栏，再次点击立即恢复显示；隐藏后从屏幕底部上滑仍可临时唤出。
3. **快捷全屏/全显**：提供「全部隐藏（全屏沉浸）」与「全部恢复显示」快捷按钮。
4. **车机桌面小组件**：支持直接添加到车机桌面，无需打开 App 即可一键切换顶部栏/底部栏。
5. **重启自动恢复（可选）**：可选开启车机重启后自动恢复上次隐藏状态。
6. **零外部依赖、横竖屏自适应**：专为比亚迪旋转大屏与夜间深色驾驶环境优化。

## 实现原理

利用 Android 10 (DiLink 3.0) 原生 `Settings.Global` 中的 `policy_control` 全局沉浸策略：

| 模式 | `policy_control` 值 |
| --- | --- |
| 仅隐藏顶部状态栏 | `immersive.status=*` |
| 仅隐藏底部导航栏 | `immersive.navigation=*` |
| 顶部 + 底部全部隐藏 | `immersive.full=*` |
| 全部恢复显示 | 清空（`""`） |

## 一、编译生成 APK

### 方式 A：GitHub Actions 云编译（推荐，本机无需安装任何环境）

项目已内置 `.github/workflows/build-apk.yml`，无需 `gradlew` 或本地 SDK：

1. 在 GitHub 上新建一个仓库（公开或私有均可）。
2. 将本目录（`/Users/alen/工作/AI项目/秦plus`）的代码推送到该仓库的 `main` 分支：
   ```bash
   cd /Users/alen/工作/AI项目/秦plus
   git init -b main
   git add .
   git commit -m "init QinPlusBarControl"
   git remote add origin <你的仓库地址>
   git push -u origin main
   ```
3. 打开 GitHub 仓库的 **Actions** 页面，等待 **Build QinPlus BarControl APK** 运行完成（约 1~2 分钟）。
4. 点进该次构建记录，在底部 **Artifacts** 区域下载 `QinPlusBarControl-APK`（解压即可得到可直接安装的 `QinPlusBarControl-v1.0.0.apk`）。

### 方式 B：本地 Android Studio 编译

1. 安装并打开 [Android Studio](https://developer.android.com/studio)。
2. 选择 **Open**，打开本目录：`/Users/alen/工作/AI项目/秦plus`。
3. 等待 Gradle 同步完成后，点击顶部菜单 **Build → Build Bundle(s) / APK(s) → Build APK(s)**。
4. 生成的 APK 位于 `app/build/outputs/apk/debug/app-debug.apk`。

## 二、安装到比亚迪车机

1. 将生成的 `app-debug.apk` 拷贝到 U 盘根目录的 `third party apps` 文件夹（或按你当前 DiLink 版本习惯的方式，如通过 U 盘/文件管理/ADB 安装）。
2. 在车机上点击安装 **秦PLUS栏位控制**。

## 三、首次一次性 ADB 授权（无需 Root）

由于修改全局 `policy_control` 需要 `WRITE_SECURE_SETTINGS` 权限，首次安装后只需授权一次（之后重启车机也保留权限，无需再次连接）：

1. 在车机上开启 **USB 调试 / 无线调试**（或使用手机连车机热点，通过「甲壳虫ADB助手」连接车机）。
2. 执行以下授权命令（App 内也内置了**一键复制命令**按钮）：

```bash
adb shell pm grant com.byd.qinplus.barcontrol android.permission.WRITE_SECURE_SETTINGS
```

3. 回到 App 点击 **「我已授权，重新检测」**，状态变为绿色「已授权」即可正常使用。

## 常见问题

- **隐藏后怎么临时操作空调或返回？**
  从屏幕顶部向下滑动可临时显示状态栏，从屏幕底部向上滑动可临时显示导航栏；松手几秒后会自动重新隐藏。
- **想永久恢复怎么办？**
  打开 App 点击「重新显示」或「全部恢复显示」，或者直接点击桌面小组件的「全显」按钮即可。
- **注意固件差异**：2021款秦 PLUS DM-i 搭载 DiLink 3.0（Android 10）原生支持 `policy_control`；若后期自行刷入过魔改高版本安卓（Android 11+）固件，系统层面移除了 `policy_control`，则需改用无障碍或 Root 方案。
