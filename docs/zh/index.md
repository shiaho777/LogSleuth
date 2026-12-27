---
layout: home

hero:
  name: LogSleuth
  text: 录制日志，排查 Android 应用崩溃
  tagline: 从最后一次点击追到出错的代码行。<br>先看示例，或在手机和平板上录制自己的应用。
  actions:
    - theme: brand
      text: 下载 APK
      link: https://github.com/shiaho777/LogSleuth/releases/latest
    - theme: alt
      text: 第一次录制
      link: '#第一次录制'
    - theme: alt
      text: 使用指南
      link: /zh/guide/

features:
  - icon: <svg aria-hidden="true" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M4 5h16M4 10h9M4 15h6M4 20h9M16 12l5 3-5 3z"/></svg>
    title: 实时查看日志
    details: 拖动右侧色带，跳到警告集中的位置。暂停列表，慢慢读完一条长消息，录制仍在继续。
    link: /zh/guide/#阅读实时日志
  - icon: <svg aria-hidden="true" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M3 6h9m4 0h5M3 12h3m4 0h11M3 18h12m4 0h2M12 4v4M10 10v4M15 16v4"/></svg>
    title: 筛选与搜索
    details: 点一行日志创建筛选，把常用条件存成预设。在结果中搜索关键词，不会改变录制内容。
    link: /zh/guide/filters
  - icon: <svg aria-hidden="true" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M21 12a9 9 0 1 1-18 0 9 9 0 1 1 18 0M16 12a4 4 0 1 1-8 0 4 4 0 1 1 8 0"/></svg>
    title: 快照与录制
    details: 按应用保存缓冲日志，选中几行单独保存，或录下接下来的操作。录制时可从通知添加书签。
    link: /zh/guide/recording-and-crashes
  - icon: <svg aria-hidden="true" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M8 3h8q2 0 2 2v14q0 2-2 2H8q-2 0-2-2V5q0-2 2-2M11 18h2"/></svg>
    title: 选择日志来源
    details: 未 Root 的手机推荐用 Shizuku 按应用采集日志。也可以通过 ADB 授权，或手动开启 Root。
    link: /zh/guide/log-access
  - icon: <svg aria-hidden="true" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M3 12h4l3-8 4 16 3-8h4"/></svg>
    title: 崩溃与 ANR 检测
    details: 对照附近日志查看 Java 崩溃、原生崩溃和 ANR，按类型决定哪些事件需要通知。
    link: /zh/guide/recording-and-crashes#崩溃与-anr-检测
  - icon: <svg aria-hidden="true" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M5 4h14v17l-7-5-7 5zM9 9h6"/></svg>
    title: 会话回放
    details: 点书签回到某次操作，查看前后的日志。也能导入 ZIP、TXT 或 LOG 文件，无需设备日志权限。
    link: /zh/guide/
---

## 第一次录制

在 Android 8.0 及以上设备上安装 [GitHub Releases](https://github.com/shiaho777/LogSleuth/releases/tag/v0.6.2) 中的 `LogSleuth-0.6.2.APK`。[0.6.2 更新内容](/releases/v0.6.2#更新内容)

1. 在欢迎页点 **采集设备日志**，[配置日志来源](/zh/guide/log-access)。进入 **日志** 页，确认状态为 **采集中**。
2. 点 **全部应用**（或 **应用**），选中目标应用。看到它的日志后，点 **录制**。
3. 切到目标应用复现问题。遇到关键操作，在录制通知里点 **书签**。
4. 点录制条上的方形停止按钮，打开 **预览日志 → 书签**。点刚才的书签查看操作前后的日志。

要给开发者发报告，也可以在 [上报](/zh/guide/recording-and-crashes#上报应用问题) 中选择应用，再点 **下一步 → 开始录制**。

[浏览应用截图](/zh/screenshots/README) · [无需授权，先体验示例报告](/zh/guide/#打开报告)

## 进阶用法

- [远程设备](/zh/guide/remote-device) · 在可信网络中通过传统 TCP ADB 录制另一台手机、平板或电视的日志。
- [自动化规则](/zh/guide/automation) · 日志命中规则时，触发 Tasker 或 MacroDroid 任务。
- [本地 MCP](/zh/guide/local-mcp) · 让同一部手机上的 AI 客户端按关键词或行号查询日志。[Termux 配置](/zh/guide/local-mcp#在-termux-中连接-stdio-客户端)
- [集成 SDK](/zh/guide/sdk) · 让用户直接从你的应用分享日志。SDK 不申请 Android 权限，不联网。

## 社区

[开发者文档](/zh/developer/) · [GitHub](https://github.com/shiaho777/LogSleuth) · [哔哩哔哩](https://space.bilibili.com/2127032909) · [QQ 群 1127256026](https://qm.qq.com/q/Gzj7CpirAs)
