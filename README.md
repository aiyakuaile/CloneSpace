# CloneSpace 分身空间

<img src="assets/logo.png" width="128" alt="CloneSpace logo" />

无限分身 Android 应用：把任意应用克隆进多个相互隔离的「空间」，每个空间模拟一台独立设备。

> CloneSpace is an unlimited app-cloning app for Android. Each clone space simulates an
> independent device — its own device/SIM identity, virtual location and Google services
> state — so cloned apps behave as if running on separate phones. Android 13+, arm64 only,
> no root required.

## 功能

- **无限分身**：空间数量不设上限（同时运行的进程数受占坑进程池限制，关掉一个释放一个）。
- **设备身份伪装**：设备/SIM 身份伪装、虚拟定位、GMS 支持、反虚拟化检测（每空间独立设备档案见路线图）。
- **免 Root**：纯用户态虚拟引擎，不需要系统权限，不修改系统。
- **干净**：移除了上游的日志上传、Telegram/GitHub/捐赠链接等与功能无关的联网行为。
- **现代设备优先**：最低 Android 13（API 33），仅 arm64-v8a，不背旧设备兼容包袱。

## 下载 / 构建

- **GitHub Actions**：每次 push 到 `main` 自动构建 debug APK，在仓库的 Actions 页面下载
  `CloneSpace-debug` artifact；推送 `v*` 标签会自动构建正式签名的 release APK 并附到 GitHub Release。
- **本地构建**：Android Studio 打开本目录即可，或命令行：

  ```bash
  ./gradlew assembleDebug
  # 产物：app/build/outputs/apk/debug/CloneSpace_<version>_arm64-v8a-debug.apk
  ```

  工具链要求：JDK 21、Android SDK Platform 35、NDK 29.0.13846066。
  `targetSdk` 故意保持 28，以保留隐藏 API 容忍度，请勿随意抬高。

## 路线图

- [ ] 自有极简 UI（空间列表、应用选择、每空间设备档案/定位设置）
- [ ] 每空间独立设备档案：创建时生成一套内部一致的身份（型号/指纹/Android ID/IMEI/MAC/运营商/时区/位置），同一空间每次启动保持不变
- [ ] Split APK / APKS 安装支持
- [ ] Android 16 兼容
- [ ] Dobby 改为源码构建，移除预编译静态库
- [ ] 去除 JitPack 依赖

## 说明与限制

- 这是用户态虚拟引擎，不是真机多用户：硬件级 Play Integrity 强完整性无法模拟，银行/支付类应用可能仍会拒绝运行。
- 32 位应用不支持（arm64-only）。

## 许可证

[Apache License 2.0](LICENSE)。

CloneSpace 基于开源项目 BlackBox / NewBlackbox（Apache-2.0）开发，引擎内部包名
`top.niunaijun.blackbox` 按上游保留。相对于上游的主要修改：移除日志上传与外部链接、
最低版本抬至 Android 13、仅 arm64、改名与新 applicationId、新的构建流水线。
第三方组件见 [THIRD-PARTY-NOTICES](THIRD-PARTY-NOTICES)，归属声明见 [NOTICE](NOTICE)。
