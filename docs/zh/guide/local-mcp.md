# 本地 MCP

## 在手机上连接

1. 在 LogSleuth 打开「设置 → 本地 MCP」，点「启动本地端口」。服务监听 `127.0.0.1:47137`。
2. 点「复制连接地址」。在同一台设备的 MCP 客户端中添加 **Streamable HTTP** 服务，把完整地址粘贴到 URL 栏。
3. 让客户端调用 `status` 查看当前日志来源和录制状态。还没授权时，可以让它调用 `open_example` 打开示例，再用 `search_logs` 在该会话里查找 `Checkout total is missing`。

这个地址只供本机连接。不要把它直接填到另一台电脑的客户端里，也不要删掉端口后面的路径。

持有地址的客户端可以读取日志、更改设置和删除会话。请只把地址交给信任的客户端。「停止 MCP」会关闭端口，并保存通过 MCP 启动的录制。每次启动都会生成新地址，重启服务后请更新客户端里的 URL。

## 用 Agent 排查日志

先[配置日志权限](./log-access.md)，再依次向客户端发送以下请求。

1. “用 `start_recording` 开始录制，告诉我会话 ID。”
2. 复现问题后发送“用 `add_bookmark` 把此刻标成‘打开设置’，然后调用 `stop_recording`。”
3. “用 `search_logs` 在刚才的会话中查找 `timeout`，再用 `read_log_context` 列出第一处匹配和前后各五行。”

已保存会话使用文件行号，实时日志使用当前来源内的序号。搜索结果会注明来源 ID，有后续结果时也会提供分页游标。

HTTP 客户端导出会话或崩溃报告后，可以用返回的传输 ID 调用 `transfer_read` 分块读取，最后调用 `transfer_close` 释放文件。导入 ZIP、TXT 或 LOG 时依次使用 `transfer_begin`、`transfer_write` 和 `transfer_commit`。

## 在 Termux 中连接 stdio 客户端

1. 安装 [Termux](https://github.com/termux/termux-app#installation)，依次运行 `pkg upgrade`、`pkg install nodejs-lts`。执行 `node --version`，确认版本为 24 或更高。
2. 从 [0.6.0 发布页](https://github.com/shiaho777/LogSleuth/releases/tag/v0.6.0) 下载 `logsleuth-mcp-0.6.0.tgz`，在文件所在目录运行 `npm install --global ./logsleuth-mcp-0.6.0.tgz`。
3. 在 LogSleuth 中启动本地端口，把复制的完整连接地址填入客户端的 stdio 配置。使用过旧版配对流程的用户需同时更新桥接包和配置。

```yaml
mcp_servers:
  logsleuth:
    command: logsleuth-mcp
    args: [serve]
    env:
      LOGSLEUTH_MCP_URL: "<粘贴复制的连接地址>"
```

如果 Agent 找不到命令，使用 `command -v logsleuth-mcp` 给出的完整路径。如果找不到解释器，使用 `command -v node` 给出的完整路径作为命令，两个参数依次填已安装的 `cli.mjs` 完整路径和 `serve`。`npm root -g` 可以找到桥接包所在目录。

在终端设置相同的环境变量后，运行 `logsleuth-mcp doctor` 可以检查连接、日志来源和录制状态。`logsleuth-mcp files` 会显示私有交换目录。把 ZIP、TXT 或 LOG 放进去，即可将文件名交给 `import_report`。通过 stdio 导出会返回完整的本地路径。

## 常见问题

| 结果 | 处理方式 |
| --- | --- |
| 连接断开或地址失效 | 打开「本地 MCP」，确认服务已启动，重新复制当前地址。修改操作中断后，先检查会话状态再重试。 |
| 缺少日志权限或来源未就绪 | 回到 LogSleuth 检查[日志权限](./log-access.md)，按系统提示授权。 |
| 需要前台或系统操作 | 回到 LogSleuth 启动所需服务，或完成 Android 的权限提示。 |
| 游标过期 | 在当前来源重新搜索。实时缓冲区只保留有限历史。 |

工具结果是否会交给模型服务商取决于 Agent 的配置。需要离线分析时，可以使用本地运行的模型。
