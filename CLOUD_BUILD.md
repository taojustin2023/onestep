# 云端打包 APK 指南

由于当前环境没有安装 Java / Android SDK，无法在这里直接编译出 APK。项目已准备好，你只需按下面任一方式在云端免费构建，约 3–5 分钟即可拿到 APK。

---

# 方法一：GitHub Actions（推荐，自动化构建）

项目里已经内置了 `.github/workflows/build-apk.yml`，上传到 GitHub 后会自动编译，并把 APK 作为「构建产物」提供下载。

请严格按下面的顺序操作。

## 第 0 步：准备账号和文件

1. 打开 <https://github.com>，右上角点 **Sign up** 注册（或 **Sign in** 登录已有账号）。
2. 找到我给你的 `OneStepPanes-build.zip`，**右键 → 解压到当前文件夹**，得到一个名为 `OneStepPanes` 的文件夹。
3. 打开这个文件夹确认里面有：`app`、`gradle`、`.github` 这几个子文件夹，以及 `build.gradle`、`settings.gradle`、`README.md` 等文件。
   - 注意：`.github` 是隐藏文件夹，Windows 需要在资源管理器「查看」里勾选「隐藏的项目」才能看到，但它确实存在。

## 第 1 步：新建仓库（Repository）

1. 登录 GitHub 后，点页面**右上角的「+」号** → 选 **New repository**。
2. 在 **Repository name** 框里填：`onestep-panes`（只能用小写字母、数字、横线）。
3. 描述（Description）可以留空。
4. 勾选 **Public**（公开，免费；Private 也可以但设置稍多）。
5. **非常关键**：下面三个选项**都不要勾选**：
   - ☐ Add a README file
   - ☐ Add .gitignore
   - ☐ Choose a license
   （勾了任何一个，后面上传会多出步骤）
6. 点绿色的 **Create repository** 按钮。

## 第 2 步：上传项目文件

1. 创建成功后，会看到一个「Quick setup」页面，中间有一行提示 **“…or drag and drop”**，下面还有个小字链接 **uploading an existing file**。
2. 点 **uploading an existing file** 链接（或直接把文件拖到那个区域）。
3. 打开第 0 步解压出来的 `OneStepPanes` 文件夹，**按 Ctrl+A 全选里面的所有内容**（包括隐藏的 `.github` 文件夹），把它们拖进网页的上传区域。
   - 或者点 **choose your files**，在弹出的窗口里选中 `OneStepPanes` 文件夹里的所有文件和子文件夹。
4. 等待上传完成，页面会列出所有文件路径，例如：
   ```
   app/src/main/java/com/onestep/panes/ui/MainActivity.kt
   app/src/main/res/values/strings.xml
   .github/workflows/build-apk.yml
   ```
   **一定要确认能看到 `app/src/main/...` 这样的多级路径**。如果所有文件都堆在根目录、没有子文件夹，说明目录结构丢了，构建会失败——这时需要重新拖，确保拖的是文件夹本身而不是散落的文件。
5. 确认无误后，拉到页面最下面，点绿色的 **Commit changes** 按钮。

## 第 3 步：启用 Actions

1. 点仓库顶部的 **Actions** 标签页。
2. 如果是第一次在这个仓库用 Actions，页面中间会出现一个黄色提示条，里面有按钮：
   **“I understand my workflows, go ahead and enable them”** —— 点它。
3. 启用后，页面左侧的 workflows 列表里应该能看到 **Build OneStepPanes APK**。

## 第 4 步：手动触发构建

1. 点左侧的 **Build OneStepPanes APK**。
2. 点右侧的 **Run workflow** 按钮，会展开一个小面板。
3. 面板里 **Branch** 选 `main`（如果列表里只有 `master` 就选 master）。
4. 再点一次绿色的 **Run workflow** 按钮。
5. 页面上方会出现一个正在转圈的构建记录，点进去可以看到实时日志。

## 第 5 步：等待并下载 APK

1. 构建大约需要 3–5 分钟，等它转圈结束变成**绿色对勾 ✅**（失败会是红色叉号 ❌）。
2. 点进这次成功的构建记录，拉到页面最底部，找到 **Artifacts** 区域。
3. 点 **OneStepPanes-debug-apk**，会下载一个 zip 包。
4. 解压这个 zip，里面就是 **app-debug.apk**——这就是可以装到手机上的安装包。

> 如果构建失败（红色 ❌），点进去看红色报错步骤的日志，把日志内容复制发给我，我帮你定位修复。

## 常见问题

- **找不到「Run workflow」按钮**：说明 Actions 没启用，回到第 3 步点那个同意按钮。
- **上传后目录结构不对**：GitHub 网页拖拽有时会丢目录。解决：确认仓库文件列表里有文件夹图标，能看到 `app`、`gradle`、`.github`。如果没有，删除文件重新上传。
- **构建一直排队（Queued）**：GitHub 免费服务器偶尔忙，等几分钟即可。
- **国内访问 GitHub 慢**：属于正常网络问题，多试几次或换个网络环境。

---

# 方法二：InCoder（纯网页，无需 Git）

1. 打开 <https://incoder.in/>，点 **Create a free account**（可用 Google 账号一键登录，或邮箱注册并验证）。
2. 登录后进入 Dashboard，把 `OneStepPanes-build.zip` 直接拖到页面上导入（也可点 **New Project** 后选上传 ZIP）。
3. 点击 **Build** → 选 **Debug APK**（测试用，无需签名）或 **Release APK**（自动生成签名 keystore）。
4. 构建完成后在 **Build History** 里下载 APK，传到手机安装。

---

# 安装到手机

1. 把 `app-debug.apk` 传到 OPPO 手机（蓝牙、QQ、数据线均可）。
2. 安装时若提示「纯净模式」拦截，去 **设置 → 安全 → 安装未知应用** 给对应文件管理器/浏览器授权。
3. 首次打开后按 App 内引导授予**悬浮窗权限**和**无障碍服务**，再打开「边缘悬浮条」开关。
