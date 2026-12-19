# C-JKTV-01 · TV 功能裁剪

基线与回滚点为 `3f469e2fe51716c2068a13b9d48f61de34a89e0d`。分支 `codex/jktv-tv`。本轮为用户确认的 TV 产品裁剪，无上游依赖合并、播放器升级或性能结论。回退时在本分支 revert 本轮提交，保留历史数据。

## 方案与依据

仅删设置行会留下后台、旧配置和 HTTP 入口。全仓删除又会破坏手机端和共用的进度、播放恢复、WebHome 及代理取流。按 Android 官方 [source sets](https://developer.android.com/build/build-variants) 和 [清单合并](https://developer.android.com/build/manage-manifests) 规则（A级一手资料），用构建变体隔离独占资源和组件，在共享入口按端处理。TV 按[方向键导航](https://developer.android.com/training/tv/get-started/navigation)核对焦点。

检查 app/build.gradle、App、Nano、PlayerSetting、PlayerManager、VodConfig 和 leanback 的设置与播放页。保留 EXO、IJK、系统内核的原有 ID 和共享恢复逻辑。重点验旧 MPV 默认值、切核、HTTP 推送、历史、CSP、普通 WebHome 和手机变体。ISO、光盘菜单及依赖 MPV 的路径需单独复核。

## 范围

移除 A02 MPV、A05 LUT 与剧照背景、B08 应用代理与分段、C01 实验室、C02 Git 云盘与仓库入口、C03 远程托管、C04 登录态学习与同步、C05 远程记录与 Webhook、C06 观影报告、C07 插件、C08 全局皮肤和脚本、C10 注入与站点编辑、C11 管理页、C13 游戏。B09、B10、B13、C16 按停用处理。保留共用实现和用户数据。后续分批迁移 JKTV 界面、交互、设置和 J01–J17、U01–U11 和 S01–S04。

## 首轮实现

- TV 的内核顺序为 EXO、IJK、系统。原编号 0、1、2 保持不变，失效的全局值 3 重置到 EXO。播放器构造、自动切核和设置读取使用同一份内核表。MPV 引擎、JNI、原生库及配置界面移出 TV。保留共用事件类型、旧配置兼容、IJK 分片代理、ISO 页缓存和播放恢复。依赖原 MPV 引擎的光盘菜单在 TV 不可用。
- 原仓已有两套构建变体。共用代码通过 PlatformServices、AppExtensions 和 WebHomeExtensions 调用可选功能。手机独占的实现、清单、资源与测试放入对应源集。TV 继续处理本地历史、备份、JAR、搜索、推送、投屏、直播、普通 HTTP 代理和 WebHome 页面回调。禁用旧设置后不清除用户原始数据。
- 清理增强设置、个性设置、播放设置、观看历史和播放控制栏入口。保留站点健康排序。首页分类确认打开站点选择，移动焦点仍走原内容逻辑。站点行高 40dp、18sp 居中，焦点蓝底，当前或勾选项黄字。列表最高 264dp。通用弹窗、完整设置布局及播放功能迁移另行验收。

## 独立安装与签名

TV 安装标识固定为 \`com.X.tv\`，大写 X。Java namespace 与原仓保持一致。FileProvider、Startup、投屏广播、播放恢复任务均使用 applicationId。TV 构建从 \`JKTV_SIGNING_DIR\` 或本机 local.properties 的 \`jktvSigningDir\` 读取独立密钥目录。未配置时只生成未签名包，不借用手机、原仓或通用调试密钥。私钥和密码不进入版本库。覆盖安装前检查证书 SHA-256 为 \`100beab25ca7a10711cd035dda3df1134e6eabd700d78f5436552ef459df965d\`。

## 验证方式

运行 `python3 scripts/verify_jktv_tv.py` 检查入口、资源、清单和保留路由。脚本也接受 TV APK 路径，用于实际包内资源检查。运行 TvKernelTest 检查内核顺序、持久化 ID 和回退。原仓的源码路径断言和整套设备回归需要分开核对。

检查点脚本提示受保护二进制路径变更。逐项比对基线与新目录，两个 ABI 下共 33 个文件的 Git 对象及模式一致。EXO、IJK、系统引擎文件、普通 Proxy 和 M3u8 处理器的 Git 对象也与基线一致。

## 分支编译

`codex/jktv-tv` 上的构建相关文件变更会触发 `JKTV TV build`。只构建电视版 ARM64 调试包，不走原仓发布流程。工作流检查实际 APK 的包名、WebHome 资源和被裁剪的库，再上传保留 7 天的构建产物。

未配置专用签名时，产物名带 `-unsigned`，需要使用原来的 TV 专用密钥签名后才能安装。要在 GitHub 直接生成可安装包，仓库 Actions Secrets 需要同时设置 `JKTV_TV_P12_BASE64` 与 `JKTV_TV_STORE_PASSWORD`。只设置其中一项或证书指纹不匹配时，工作流失败并停止上传。后续升级须沿用同一把密钥。
