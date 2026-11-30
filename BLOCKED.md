# 受阻项

## iOS CI 长期排队（2026-11-30 20:18）

`ci.yml` 的 `ios` job 从 19:56 起持续 `queued`，至今未分配到 `macos-26` 运行器；同一 run 的 `android`、`harmony`、`ssot-and-rust` 都已 success。iOS 侧改动（`NativeTorrentPayload` 四个网盘字段、`NativeNetdiskPreview` 模型、预览弹窗、搜索 `success=false` 错误提示）因此还没有获得 CI 编译验证。

已尝试：连续等待多个 run、刻意减少推送频率避免 concurrency 取消它。

需要：确认 GitHub Actions 的 macOS 分钟配额是否耗尽（免费额度每月 2000 分钟，`release.yml` 的 build-ios 今天已跑过一次）；恢复后重跑 `gh workflow run ci.yml -R thntime/MoviePilot-App --ref v2`。

## 2026-11-30 22:33 更新

用户决定「先不管 iOS」。iOS 侧代码保留在 v2 分支（a93e058 起），不做额外验证；Android 与鸿蒙已通过 CI。等 macOS 运行器恢复后随时可重跑 gh workflow run ci.yml -R thntime/MoviePilot-App --ref v2 补验。
