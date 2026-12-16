# 更新日志

本文件记录 TelemetryCleaner 各版本的更新说明。推送 `v*` 标签触发自动发布时，GitHub Actions 会自动提取对应版本章节作为 GitHub Release 正文，并在末尾附加 `Full Changelog` 对比链接。

<!--
发版前请在此处添加新版本章节（标题匹配 tag 名即可，如 `## [vX.Y] - YYYY-MM-DD` 或 `## vX.Y`）：

## [vX.Y] - YYYY-MM-DD

- 新功能或改进说明
- 修复的问题说明
-->

## [v1.7] - 2026-12-16

1. 新增交互式「权限配置指南」页面（覆盖 Shizuku 与 Dhizuku 增强配置步骤、多用户/分身动态预警、vivo 账号与 OriginOS 7 激活排坑说明），并在操作 `com.oplus.olc` / `com.vivo.devicereg` 等受保护组件前主动提示主空间与分身边界；
2. 全面重写全部 19 项内置组件的详情说明为「隐私风险」，直白列出拆包/抓包核实的敏感数据采集内容与隐私威胁；
3. 自动清理改为按「空间 + 包名」跟踪通过本应用手动卸载过的系统组件并在重新安装后再次清理，手动恢复或停用后停止跟踪；同步修复华为/荣耀/摩托罗拉 `android.uid.phone`（UID 1001）组件的后台身份校验，以及空跟踪列表下的空间存在性校验；
4. 正式纳入摩托罗拉 / 联想 `com.motorola.regservice`（拆包核实移动 DM + 电信自注册），并为华为 / 荣耀 `UEInfoCheck` 补齐中国联通归属；
5. 自定义组件添加流程新增精确包名校验与应用图标/名称预览，同时移除误导性的 Dhizuku 冻结/隐藏回退（保留历史「已隐藏」组件恢复能力）；
6. 首页顶部概览分离「已安装」与「已停用或已隐藏」计数，优化操作确认弹窗视觉提示，并完善 Shizuku+（`af.shizuku.plus.api`）的检测、拉起与设备所有者发现（[#100](https://github.com/Eynnzerr/TelemetryCleaner/pull/100)）；
7. 安装最低版本由 Android 10（API 29）下调至 Android 9（API 28），并按系统版本处理 `cmd package install-existing` 的 `--wait` 参数以修复 Android 9 组件恢复失败问题（[#94](https://github.com/Eynnzerr/TelemetryCleaner/pull/94)）；
8. 同步更新社区机型实测与反馈文档至 2026-12-16（含 [#121](https://github.com/Eynnzerr/TelemetryCleaner/pull/121) 等实机报告）。

## [v1.6] - 2026-11-26

1. Shizuku 模式新增可选的「Dhizuku 增强」通道（设置 → 权限来源，默认关闭）：在纯 shell 身份（UID 2000）被系统卸载或冻结拦截时，自动通过已激活并授权的 Dhizuku（设备所有者）代理 `PackageInstaller` / `DevicePolicyManager` 处理主空间受保护组件，支持「已隐藏」状态识别与恢复，并将 `com.rosan.dhizuku` 加入受保护包名单（[#52](https://github.com/Eynnzerr/TelemetryCleaner/issues/52)）；
2. 操作结果面板在已开启 Dhizuku 增强且主空间操作失败、但 Dhizuku 未安装 / 未激活 / 未授权时，直接展示状态提示与快捷操作按钮，授权或激活后实时更新就绪状态；
3. 重新在 OPPO / 一加 / realme 分组保留 `com.oplus.olc`（OLC 日志服务，默认不加入自动清理），并补充未 Root ColorOS 16 真机通过 Dhizuku 卸载与恢复的实测报告；
4. 移除「卸载失败时尝试冻结」设置项及卸载自动回落停用逻辑，保留操作确认页中的手动「仅冻结」切换。

## [v1.5.1] - 2026-11-24

1. 修复 Android 12–15 设备在批量扫描阶段因 AOSP `PackageManagerService` 输出顶格 `overlay paths:` 行导致解析提前截断、组件检出为 0 的问题（[#46](https://github.com/Eynnzerr/TelemetryCleaner/issues/46)）；
2. 同步修复单包详情与权限解析在 Android 12–15 顶格 `overlay paths:` 及 `Suspend params:` 场景下截断多空间或运行时权限状态的问题，并在批量扫描零命中时增加系统框架包完整性校验与逐包回退兜底。

## [v1.5] - 2026-11-23

1. 全面翻新应用界面与交互动效，优化主页、设置页和组件详情页的浏览与批量操作体验；
2. 操作确认页新增「仅冻结」选项，可直接停用组件并保留数据；自动清理也会保留已手动冻结的组件，不再误卸载；
3. 「设置 → 组件检查清单」支持手动输入包名添加自定义测试组件，内置常见系统核心包保护名单，防止误操作导致系统异常；
4. 修复部分机型扫描较慢或触发系统重启的问题（[#5](https://github.com/Eynnzerr/TelemetryCleaner/issues/5)），提升扫描速度及多空间/分身下的稳定性。

## [v1.4] - 2026-11-17

- 支持 Root 模式使用：如果手机已 Root，可在授权后选择 Root 模式直接进行组件卸载，不再强绑定 Shizuku（[#19](https://github.com/Eynnzerr/TelemetryCleaner/issues/19)、[#17](https://github.com/Eynnzerr/TelemetryCleaner/issues/17)）。
- 支持卸载小米遥测组件，详见 [#2](https://github.com/Eynnzerr/TelemetryCleaner/issues/2)。征集 OPPO 等更多厂商的自带遥测组件线索ing。

## [v1.3] - 2026-11-13

1. 优化页面切换动效和部分文字描述；
2. 新增“卸载失败时尝试停用”配置，默认开启。当两级卸载策略均失效，尝试改走冻结命令兜底。冻结将停用目标组件，使其无法继续进行数据收集+上报，但不会清除其已有数据+缓存；
3. 卸载、冻结均失败时，新增日志复制按钮，可复制失败日志提交作者进行反馈，帮助排查。

（注：1.3 实质并未解决 vivo 的电信/移动组件无法卸载的问题。肘击了一天 vivo 失败了，暂时只能先以冻结兜底，后续继续研究非 root 方案；另外已有用户反馈 vivo 卸载 Device Management 后通话录音功能失效的情况，请 vivo 用户谨慎判断是否执行卸载/冻结！）

## [v1.2] - 2026-11-12

1. 新增针对 Android 17 的 `app_process` + `deletePackageAsUser` 一次性卸载兜底，ColorOS 17 实测可用。
2. 放开小米、vivo 等厂商的卸载/恢复的组件身份条件限制；如组件无 APK 保留，新增“卸载不可恢复”提示。

## [v1.1] - 2026-11-11

- 补充扫描失败时的原因说明与提示。

## [v1.0] - 2026-11-11

- 首个正式版本发布：支持通过 Shizuku 检测、卸载与恢复国产 Android 固件预置的运营商遥测组件。
