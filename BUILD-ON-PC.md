# 在本地电脑构建 clean-clone 里程碑 1

VM 构建被网络策略拦截（Java 本地 TCP 被禁，Gradle Worker Daemon 连不上），
所以这份源码包供你在本地 Windows 电脑上构建验证。代码已完成三处裁剪：
删除上游日志上传、minSdk 33 + 仅 arm64、删除 GitHub/Telegram 链接。

## 环境要求
- JDK 21（Android Studio 自带 JBR 21 也可以；注意不要用 JDK 17，工程要求 VERSION_21）
- Android SDK Platform 35、Build Tools 35.0.0
- NDK 29.0.13846066（在 Android Studio 的 SDK Manager 里装；若只能装到
  29.0.14206865，把 `app/build.gradle` 和 `Bcore/build.gradle` 里的
  `ndkVersion` 改成已装版本即可）
- Gradle 8.14.5（工程自带 wrapper，首次构建自动下载）
- 构建时需要联网下载依赖（google / mavenCentral / jitpack）

## 方法一：Android Studio（推荐）
1. 解压 `clean-clone-milestone1-src.zip`，用 Android Studio 打开解压出的
   `clean-clone-milestone1` 目录（不要打开里面的子目录）。
2. 等待 Gradle Sync 完成。若提示 JDK 版本不对，在
   Settings → Build Tools → Gradle 里把 Gradle JDK 选成 21。
3. 菜单 Build → Build App Bundle(s) / APK(s) → Build APK(s)。
4. APK 在 `app/build/outputs/apk/debug/` 下（arm64 分包，
   形如 `app-arm64-v8a-debug.apk`）。

## 方法二：命令行
在解压目录里执行（Windows）：
```
set JAVA_HOME=<你的 JDK 21 路径>
gradlew.bat assembleDebug
```
APK 位置同上：`app\build\outputs\apk\debug\`。

## 构建后请核对
- APK 大小（预期 5 MB 上下，arm64 单包）
- 解压 APK 看 `lib/` 下是否只有 `arm64-v8a`
- 装到 Android 13+ 真机上打开，确认主界面能进、能添加分身

把构建结果（成功/失败日志、APK 大小）发回来即可，后续裁剪和
每空间独立设备档案的改造继续在 VM 里做，构建验证走你本地。

## 备注
- `local.properties` 已从源码包中移除，Android Studio 打开时会自动生成。
- targetSdk 故意保持 28（隐藏 API 容忍度），不要改高。
- applicationId 目前还是上游的 `top.niunaijun.blackbox`，
  改名换包是下一阶段的事，构建验证阶段先不动。
