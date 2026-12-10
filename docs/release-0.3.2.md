# Duplex for Android 0.3.2

正式包 `com.duplex.mobile`，与旧的 `com.duplex.mobile.next` 并存，不覆盖旧版。
签名证书：`CN=Duplex, OU=Mobile, O=Duplex Project`（与旧正式版同一密钥）。

## 本版

- **C+B 视觉**：白天暖沙卡片 + 冷灰中性，夜间 Quiet Graphite；橙色用于关键动作
- **水豚运行提示**：AI 执行时随机出现 18 句中文水豚短句（首次 1.2–3s，停留 4–6s，间隔 8–18s）
- **单轮工具上限**：默认 60 次，设置 → Agent 内 1–200 可调
- **审批三档**：严格 / 仅关键 / 全自动，面板右下角切换并持久化
  - 严格：每次工具调用都确认
  - 仅关键：读取/导航/滚动自动放行；点击、输入、脚本仍确认
  - 全自动：不逐次确认
- **正式版检查更新**：从本仓库 GitHub Releases 检查；下载后校验 APK 签名，再交给系统安装器
- **顶部急停**：左侧红色停机图标 + 「急停」
- **模型预设**：DeepSeek、MiniMax、Kimi、智谱 GLM、通义千问、Ollama

## 安装

Android 直接安装 `Duplex-Android-0.3.2.apk`。旧 `.next` 预览版保留。

## 已知限制

- 更新检查是手动触发，未做后台自动轮询
- 尚未接入 Shizuku / Termux
- targetSdk 34，Android 16 上仍可运行
- MiniMax 预设需要账户本身具备聊天额度，否则接口会返回 402
