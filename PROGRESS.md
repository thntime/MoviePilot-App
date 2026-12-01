# PROGRESS · App 搜索修复与网盘接入

## 任务 0 取证结论（2026-11-30 19:05）

- 生产站点：只有两个，CloudSaver（id=1，kind=cd，`http://thntime.fun:8008/`）与 PanSou（id=2，kind=ps，`http://thntime.fun:3300/`），都 active、都可达（curl 返回 200）。没有 PT 站点。
- 站点认证字段 apikey/token/cookie 全空；CD/PS 走 `auth_type=auth`，这是正常形态。
- 生产日志持续报「用户未认证，无法使用站点功能」来自 `torrents.py`，是 PT 站点功能告警，与 CD/PS 站点无关。
- App 侧：`ResourceItemDto` 只有 PT 字段，后端 `Context.torrent_info` 里的 `download_type`、`netdisk_platform`、`enclosure` 全部被丢弃；列表没有网盘标识，也没有预览入口。
- 判定：后端搜索链路可用（站点可达、无报错），「搜索为空或报错」的主因在 App 解析与展示层——网盘条目认不出、失败与空结果不区分。

## 进度

- [x] 任务 4 CI 启用：ci.yml 从 disabled_manually 恢复；run 46407726129 的 ssot-and-rust / harmony / android 均 success，iOS job 仍在排队。
- [x] 任务 2 Android：ResourceItemDto 补 download_type/netdisk_platform/share_code/share_url，parseItems 解析，列表显示平台徽章与分享码（网盘条目不再显示 0 B / 0 做种）；新增 searchResourcesKeepsNetdiskFields 回归测试。
- [x] 任务 2 iOS：NativeTorrentPayload 补四字段，卡片显示平台徽章与分享码（share_url 回退 enclosure）。
- [x] 任务 2 鸿蒙：MpResourceItem 补四字段，DownloadPages 显示平台徽章与分享码。
- CI run 46410171209：ssot-and-rust / android / harmony 均 success，iOS 仍在排队。
- [x] 任务 1 Android：Repository 记录 lastSearchError（非 2xx 与 success=false 都带原因），搜索页按错误/无资源分别渲染，补单测。
- [ ] 任务 1 iOS / 鸿蒙：错误提示与空结果区分
- CI run 46414232496：ssot-and-rust / android / harmony success，iOS 排队中。
- [x] 任务 3 Android：新增 previewNetdiskShare（POST /netdisk/share/preview，403 转权限提示）、NetdiskPreviewSheet 弹窗、搜索页预览入口；补两条单测（响应解析、403 提示）。
- [x] 任务 3 iOS：NativeNetdiskPreview/File 模型、previewNetdiskShare（POST JSON）、网盘条目「预览」按钮与 sheet 弹窗（加载/错误/文件清单/建议集数）。
- [x] 任务 3 鸿蒙：MpNetdiskPreview/File、previewNetdiskShare、预览按钮与 bindSheet 弹窗。
- [x] 任务 1 iOS：搜索 envelope success=false 时显示后端 message 并置 loadFailed。
- [x] 任务 1 鸿蒙：runSearch 失败写 notice，不再静默空列表。
- CI run 46412328493：ssot-and-rust / android / harmony 均 success，iOS 仍在排队（macOS runner 紧张，未验证 iOS 改动）。
### CI 状态（2026-11-30 20:28）

- run 46417365999：ssot-and-rust / android / harmony 均 success；ios 从 19:56 起持续 queued，未分配 macos-26 运行器，详见 BLOCKED.md。
- 本机 python tools/sync-all.py --check 通过。

### 收尾（2026-11-30 22:33）

- 用户决定先不管 iOS 的 CI 验证。
- 最终状态：Android 与鸿蒙的模型、列表展示、预览弹窗、搜索错误提示全部完成且 CI success；iOS 同套代码已提交但未获 CI 验证；sync-all --check 通过。
- run 46418716574：android / harmony / ssot-and-rust success，ios cancelled。
### 四段版本改造与重新打包（2026-11-30 23:25）

- 版本体系改为 a.b.c.n：VERSION=2.0.16.1，BUILD_NUMBER=37，versionCode=2001637。
- sync-version.py 支持四段；iOS MARKETING_VERSION、鸿蒙 versionName、Rust Cargo version 取前三段；Android versionName 保留四段。
- release.yml tag 正则放开四段；verify-hap.py 与 build-ipa.sh 按前三段比对平台字段。
- release run 46447882294：prepare / build-android / build-harmony success，build-ios 持续 queued（macOS 运行器配额），publish-release 依赖三端，release 尚未发布。
### v2.0.16.1 双端发布（2026-12-01 15:39）

- release.yml 新增 skip_ios 输入，build-ios 按其跳过；publish-release 的 needs 去掉 build-ios，iOS 包改为可选产物。
- run 46599038338：prepare / build-android / build-harmony / publish-release 全 success，build-ios skipped。
- Release v2.0.16.1 已发：android-arm64-v8a.apk 93.9MB、android-universal.apk 145.9MB、harmony-unsigned.hap 71.8MB、SHA256SUMS。
- iOS 包待 macOS 配额恢复后以 skip_ios=false 重跑补发。
