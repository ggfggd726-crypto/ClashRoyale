# AI 实验控制台（手机云编译版）

## 本版内容
- 卡组名称、8张卡牌及费用编辑、自动保存
- 卡组 JSON 导出
- 截图本地预览、手动局势观察与复盘记录
- 策略实验记录、模拟数据生成/停止
- JSON 备份导出
- Android WebView 工程
- GitHub Actions 云端编译 APK 工作流（手动触发 + main/master 推送触发）

## 用手机云编译
1. 解压本工程 ZIP。
2. 在 GitHub 网页创建一个新仓库。
3. 将本文件夹中的项目文件上传到仓库根目录（确保 `.github/workflows/android-build.yml` 一并上传）。
4. 打开仓库 `Actions` 页面，选 `Android APK Build`，点击 `Run workflow`。
5. 等待工作流显示绿色成功。
6. 打开完成的工作流记录，页面底部 `Artifacts` 下载 `AI-experiment-console-debug-apk`，解压得到 `app-debug.apk` 并安装。

GitHub Actions 需登录 GitHub 账户，免费额度/限制以账户当前规则为准。


## 本地编译
Android Studio 打开工程，或在配置 Android SDK 的环境中执行 `gradle assembleDebug`。

## 边界
此应用当前是本地实验记录、截图预览与模拟数据工具；不含游戏自动识别、自动操作或作弊控制功能。模拟结果不代表真实战绩。
