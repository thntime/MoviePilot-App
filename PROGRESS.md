# PROGRESS · App 搜索修复与网盘接入

## 任务 0 取证结论（2026-11-30 19:05）

- 生产站点：只有两个，CloudSaver（id=1，kind=cd，`http://thntime.fun:8008/`）与 PanSou（id=2，kind=ps，`http://thntime.fun:3300/`），都 active、都可达（curl 返回 200）。没有 PT 站点。
- 站点认证字段 apikey/token/cookie 全空；CD/PS 走 `auth_type=auth`，这是正常形态。
- 生产日志持续报「用户未认证，无法使用站点功能」来自 `torrents.py`，是 PT 站点功能告警，与 CD/PS 站点无关。
- App 侧：`ResourceItemDto` 只有 PT 字段，后端 `Context.torrent_info` 里的 `download_type`、`netdisk_platform`、`enclosure` 全部被丢弃；列表没有网盘标识，也没有预览入口。
- 判定：后端搜索链路可用（站点可达、无报错），「搜索为空或报错」的主因在 App 解析与展示层——网盘条目认不出、失败与空结果不区分。

## 进度

- [ ] 任务 1 三端搜索修复
- [ ] 任务 2 网盘条目展示
- [ ] 任务 3 分享预览
- [ ] 任务 4 启用 CI 并验证
