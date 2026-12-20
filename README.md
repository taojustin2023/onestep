# 一步窗格 (OneStepPanes)

一个致敬**锤子科技 One Step** 的 Android 多窗口效率工具，参考了 `格窗Lite-1.0.9-4e3f3444.apk` 的核心交互，并针对 **OPPO ColorOS 17** 做了适配。

---

## 一、APK 深度分析结论（格窗 Lite）

### 1. 基本信息
- 应用名：格窗 Lite，口号「一个大窗 · 多个小窗」「一屏放下多个应用」
- 目标系统：ColorOS / realme UI / 一加 OxygenOS / 小米 HyperOS
- 核心能力：最多 12 个小窗（前 4 个免费），工作台、边缘手势、剪贴板历史、拖拽分享、场景保存、沉浸模式

### 2. 交互还原（来自官方截图）
- **顶栏**：三个胶囊标签「近期图片（蓝）/ 近期文件（粉）/ 粘贴板（剪刀）」，下接一个深色玻璃质感下拉面板
- **图片面板**：按「今天 / 昨天」分组，长按多选、拖拽生成缩略图（带「搜送」标签）
- **文件面板**：近期文件列表 + 「添加边栏联系人/应用/拖拽分享快捷方式」
- **粘贴板面板**：空状态显示大号半透明剪刀 + 「粘贴板为空，复制或剪切过的文字会出现在这里」
- **侧边栏**：左右可选，垂直排列常用应用图标、编辑/设置按钮，底部快捷入口

### 3. 关键字符串（从 resources.arsc 提取）
开启方式：屏幕边缘悬浮条 / 右下角斜滑 / 左下角斜滑 / 状态栏滑动 / 双指上下滑；
特性：价格比较、分享到小窗、剪贴板记录与保存期限、常用应用、分身、休眠应用、小窗静音、置顶/图钉、大窗小窗互换、沉浸模式（小窗收起为 Dock 图标）、壁纸模糊、顶栏标题、电池与网络信息、付款与扫一扫、屏幕录制/截图、许可解锁（支付宝/微信/PayPal/银行卡+QQ群+机器码）、多语言。

---

## 二、本项目实现范围

| 模块 | 说明 |
|------|------|
| 边缘悬浮条 (`EdgeBarService`) | 前台服务 + `TYPE_APPLICATION_OVERLAY`，可拖动、贴边吸附，点击打开工作台 |
| 工作台 (`WorkbenchActivity`) | 深色调 One Step 风格顶栏 + 三标签 + 拖放面板 + 侧边栏 + 大窗/小窗槽位 |
| 拖拽分享 | 图片/文件长按拖拽，绿色高亮投放区，落入小窗/大窗以 `ACTION_VIEW` 或 `ACTION_SEND` 启动 |
| 系统分享入口 (`ShareToPaneActivity`) | 接收 `text/plain` / `image/*` / `SEND_MULTIPLE`，选择进入大窗或 1~3 号小窗 |
| 剪贴板历史 | 本地 JSON 存储，置顶/移除/复制链接，惰性记录 |
| 工作场景 | 保存一组应用（大窗 + 小窗），一键同时启动 |
| 常用应用 | 从启动器应用列表勾选（最多 20 个），显示在侧边栏 |
| 设置 | 外观、手势、剪贴板、小窗数量上限等 |
| 快捷开关 | Quick Settings Tile + 开机自启 |

### 多窗口策略（重要）
Android 对第三方应用切换其他应用进入“小窗/分屏”有严格限制。本项目采用**尽力而为**策略：

1. `FLAG_ACTIVITY_LAUNCH_ADJACENT | FLAG_ACTIVITY_NEW_TASK`（官方分屏 API，AOSP 类系统可用）
2. 无障碍服务 `GLOBAL_ACTION_TOGGLE_SPLIT_SCREEN`（OEM 系统回退）
3. `MultiWindowController.FreeformBackend` 扩展点（可接入 Shizuku / root 实现真悬浮窗，默认未启用）

> ColorOS 17 对后台启动 Activity 和悬浮窗有额外限制。请在系统设置中允许本应用的「自启动」「悬浮窗」「后台弹出界面」权限。真实的分屏/悬浮窗效果以 ColorOS 实际行为为准。

---

## 三、工程结构

```
OneStepPanes/
├── app/src/main/java/com/onestep/panes/
│   ├── core/            MultiWindowController（多窗口启动策略）
│   ├── data/            数据模型
│   ├── repo/            应用列表 / 媒体 / 剪贴板 / 场景仓库
│   ├── service/         悬浮条 FGS / 无障碍 / QS Tile
│   ├── receiver/        开机自启
│   ├── view/            EdgeBarView（边缘条自定义视图）
│   └── ui/              主界面 / 工作台 / 分享 / 设置 / 场景 / 关于 + adapters
├── app/src/main/res/    深色主题、形状、矢量图标、自适应启动图标
└── app/build.gradle     Kotlin + AGP 8.5.2, compileSdk 35, minSdk 26
```

---

## 四、编译与安装

1. 用 Android Studio（Hedgehog 或更新）打开 `OneStepPanes/` 目录
2. 等待 Gradle 同步完成
3. `Build → Build Bundle(s)/APK(s) → Build APK(s)`
4. 将 `app/build/outputs/apk/debug/app-debug.apk` 安装到手机

首次启动后：
1. 在主界面授予「悬浮窗权限」和「无障碍服务」
2. 打开「边缘悬浮条」开关
3. 在「常用应用」中勾选常用 App
4. 点击边缘条手柄或工作台图标进入工作台

---

## 五、与格窗 Lite 的差异 / 限制

- 未实现付费解锁、机器码绑定、价格比较、屏幕录制、扫一扫、主题付费等商业功能
- 小窗“自由窗口（任意尺寸/位置）”需要 Shizuku/root，默认仅提供扩展点，未内置
- 剪贴板监听需要常驻后台服务，受 Android 后台限制，本版本以手动添加为主
- 未实现壁纸模糊、分身应用识别、小窗静音等 OEM 深度定制功能

---

## 六、参考素材

- 官方 UI 截图：`onestep_imgs/kb_overview.png`、`kb_topbar.png`、`kb_share.png`
- APK 解包分析产物：`apk_analysis/AndroidManifest.xml.txt`、`apk_analysis/dex_strings.txt`、`apk_analysis/arsc_all_strings.txt`
