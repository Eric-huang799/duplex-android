# Duplex for Android 0.3.2

正式包 `com.duplex.mobile`，与旧的 `com.duplex.mobile.next` 并存，不覆盖旧版。

## 本版

- C+B 视觉：白天暖沙卡片 + 冷灰中性，夜间 Quiet Graphite；橙色用于关键动作
- 设置页「关于与更新」：从 GitHub Releases 检查新版本
- 更新包下载后校验签名（必须与当前安装包一致），再交给系统安装器
- 版本 0.3.2（versionCode 4）

## 安装

Android 直接安装 `Duplex-Android-0.3.2.apk`。旧 `.next` 预览版保留。

## 已知限制

- 更新检查是手动触发，未做后台自动轮询
- 尚未接入 Shizuku / Termux
- targetSdk 34，Android 16 上仍可运行
