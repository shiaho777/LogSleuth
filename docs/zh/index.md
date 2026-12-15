---
layout: home

hero:
  name: LogSleuth
  text: 录制与回放 Android 日志
  tagline: 标记故障发生的时刻，查看前后日志，把可回放的报告发给开发者。支持 Android 8.0 及以上。
  actions:
    - theme: brand
      text: 下载 Android APK
      link: https://github.com/shiaho777/LogSleuth/releases/latest
    - theme: alt
      text: 打开第一份报告
      link: /zh/guide/
    - theme: alt
      text: 集成 SDK
      link: /zh/guide/sdk

features:
  - icon: <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M4 5h16v14H4z"/><path d="M8 9h8M8 13h5"/></svg>
    title: 从书签回到现场
    details: 打开示例报告，找到「点击支付」书签，顺着警告定位到异常堆栈。
    link: /zh/guide/
  - icon: <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M12 3l8 4v5c0 5-3.5 8.5-8 10-4.5-1.5-8-5-8-10V7z"/></svg>
    title: 选择日志来源
    details: 未 Root 的手机可用 Shizuku 或 ADB 授权。已有 Root 的设备也可以手动开启。
    link: /zh/guide/log-access
  - icon: <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M4 18h4l3-9 4 13 2-6h3"/></svg>
    title: 在日志中定位错误
    details: 按应用、级别和关键词缩小范围，沿右侧色带跳到错误集中的位置。
    link: /zh/guide/filters
  - icon: <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><rect x="3" y="4" width="18" height="16" rx="2"/><path d="M7 9h10M7 13h6"/></svg>
    title: 录制与回放
    details: 保存当前日志或录下复现过程，查看 Java 崩溃、原生崩溃和 ANR。
    link: /zh/guide/recording-and-crashes
  - icon: <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M12 3v12"/><path d="M8 11l4 4 4-4"/><path d="M4 19h16"/></svg>
    title: 让 Agent 查询日志
    details: 把同一部手机上的 MCP 客户端连接到 LogSleuth，按行号查看错误前后的日志。
    link: /zh/guide/local-mcp
  - icon: <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="9"/><path d="M12 7v5l3 2"/></svg>
    title: 在应用中集成 SDK
    details: 只采集宿主应用的日志、Java 崩溃和 ANR。无需申请权限，SDK 不联网。
    link: /zh/guide/sdk
---

<div class="wta-home">

## 下载与升级

从 [GitHub Releases](https://github.com/shiaho777/LogSleuth/releases/latest) 下载 `LogSleuth-*.APK`。如果之前通过 Termux 连接 MCP，请查看 [0.5.0 迁移说明](/releases/v0.5.0#更新内容)。

[查看应用截图](/screenshots/README)

## 更多用法

- [读取另一台设备的日志](/zh/guide/remote-device) · 使用传统 TCP ADB 连接手机、平板或电视。
- [自动化广播](/zh/guide/automation) · 把匹配的日志发送给 Tasker 或 MacroDroid。
- [开发者文档（英文）](/developer/) · 了解项目架构、构建和发布流程。

## 社区

| 平台 | 入口 |
| --- | --- |
| GitHub | [github.com/shiaho777/LogSleuth](https://github.com/shiaho777/LogSleuth) |
| 哔哩哔哩 | [space.bilibili.com/2127032909](https://space.bilibili.com/2127032909) |
| QQ 群 | 1127256026 —— [点击加入群聊](https://qm.qq.com/q/Gzj7CpirAs) |

</div>
