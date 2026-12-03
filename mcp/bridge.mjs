import { randomUUID } from "node:crypto";
import { constants } from "node:fs";
import { mkdir, open, rename, unlink } from "node:fs/promises";
import { homedir } from "node:os";
import { join } from "node:path";

const configDirectory = join(process.env.XDG_CONFIG_HOME || join(homedir(), ".config"), "logsleuth-mcp");
export const transferDirectory = join(configDirectory, "files");
const pathnamePattern = /^[^/\\\u0000-\u001f\u007f]{1,150}\.(zip|txt|log)$/iu;
const maxResponse = 512 * 1024;
const maxFileSize = 256 * 1024 * 1024;
const chunkSize = 32_768;

export class BridgeError extends Error {
  constructor(code, message) {
    super(message);
    this.code = code;
  }
}

function localEndpoint(value) {
  if (!value) throw new BridgeError("CONNECTION_URL_REQUIRED", "Set LOGSLEUTH_MCP_URL to the connection URL copied from LogSleuth.");
  let url;
  try {
    url = new URL(value);
  } catch {
    throw new BridgeError("INVALID_URL", "Copy the complete local connection URL from LogSleuth.");
  }
  if (url.protocol !== "http:" || url.hostname !== "127.0.0.1" || !url.port ||
      url.username || url.password || url.search || url.hash || !/^\/mcp\/[0-9a-f-]{36}$/u.test(url.pathname)) {
    throw new BridgeError("INVALID_URL", "Use the local connection URL from LogSleuth.");
  }
  return url;
}

async function withBridge(value, run, { signal } = {}) {
  const url = localEndpoint(value);
  const version = "2025-11-25";
  let nextId = 1;
  async function send(method, params, notification = false) {
    const id = notification ? undefined : nextId++;
    const timeout = AbortSignal.timeout(30_000);
    try {
      const response = await fetch(url, {
        method: "POST", redirect: "error", signal: signal ? AbortSignal.any([signal, timeout]) : timeout,
        headers: { "Content-Type": "application/json", "Accept": "application/json, text/event-stream",
          "MCP-Protocol-Version": version },
        body: JSON.stringify({ jsonrpc: "2.0", id, method, params }),
      });
      if (!response.ok) {
        await response.body?.cancel();
        throw new BridgeError(response.status === 404 ? "URL_EXPIRED" : "HTTP_ERROR",
          response.status === 404 ? "Copy the current connection URL from LogSleuth." : "LogSleuth rejected the request.");
      }
      if (notification && response.status === 202) return;
      const chunks = [];
      let length = 0;
      for await (const chunk of response.body) {
        length += chunk.length;
        if (length > maxResponse) throw new BridgeError("INVALID_RESPONSE", "Unexpected response size.");
        chunks.push(chunk);
      }
      const reply = JSON.parse(Buffer.concat(chunks).toString("utf8"));
      if (reply.jsonrpc !== "2.0" || reply.id !== id || !reply.result) {
        throw new BridgeError("INVALID_RESPONSE", "Unexpected MCP response.");
      }
      return reply.result;
    } catch (error) {
      if (error instanceof BridgeError) throw error;
      if (signal?.aborted) throw new BridgeError("CANCELLED", "Request cancelled. Check state before retrying a write.");
      throw new BridgeError("DISCONNECTED", "Check the local service and its connection URL before retrying.");
    }
  }
  const hello = await send("initialize", { protocolVersion: version, capabilities: {},
    clientInfo: { name: "logsleuth-termux", version: "1" } });
  if (hello.protocolVersion !== version) throw new BridgeError("VERSION_MISMATCH", "Install the matching LogSleuth bridge.");
  await send("notifications/initialized", {}, true);
  return run({
    async call(name, args = {}) {
      const result = await send("tools/call", { name, arguments: args });
      if (result.isError) throw new BridgeError(result.structuredContent?.code ?? "TOOL_FAILED",
        result.structuredContent?.message ?? "The operation failed.");
      if (!result.structuredContent || typeof result.structuredContent !== "object") {
        throw new BridgeError("INVALID_RESPONSE", "The tool returned invalid data.");
      }
      return result.structuredContent;
    },
  });
}

function validateFileName(value) {
  if (typeof value !== "string" || !pathnamePattern.test(value)) {
    throw new BridgeError("INVALID_FILENAME", "Use a ZIP, TXT, or LOG basename in the private transfer directory.");
  }
}

async function importReport(connection, filename) {
  validateFileName(filename);
  const source = await open(join(transferDirectory, filename), constants.O_RDONLY | constants.O_NOFOLLOW)
    .catch(() => { throw new BridgeError("FILE_UNAVAILABLE", "Place a regular file in the private transfer directory."); });
  let transferId;
  try {
    const stat = await source.stat();
    if (!stat.isFile() || stat.size < 1 || stat.size > maxFileSize) {
      throw new BridgeError("INVALID_FILE", "Use a regular ZIP, TXT, or LOG file up to 256 MiB.");
    }
    ({ transferId } = await connection.call("transfer_begin", { filename, size: stat.size }));
    const chunk = Buffer.alloc(chunkSize);
    for (let offset = 0; offset < stat.size;) {
      const { bytesRead } = await source.read(chunk, 0, Math.min(chunkSize, stat.size - offset), offset);
      if (!bytesRead) throw new BridgeError("FILE_CHANGED", "The source file changed during import.");
      const data = chunk.subarray(0, bytesRead).toString("base64");
      const response = await connection.call("transfer_write", { transferId, offset, data });
      offset += bytesRead;
      if (response.offset !== offset) throw new BridgeError("INVALID_RESPONSE", "Unexpected upload position.");
    }
    const result = await connection.call("transfer_commit", { transferId });
    transferId = undefined;
    return result;
  } finally {
    if (transferId) await connection.call("transfer_close", { transferId }).catch(() => {});
    await source.close();
  }
}

async function exportReport(connection, metadata) {
  const { transferId, filename, size } = metadata;
  let partial;
  try {
    validateFileName(filename);
    if (!Number.isSafeInteger(size) || size < 0) throw new BridgeError("INVALID_RESPONSE", "Unexpected export size.");
    await mkdir(transferDirectory, { recursive: true, mode: 0o700 });
    const target = join(transferDirectory, randomUUID() + "-" + filename);
    partial = target + ".partial";
    const out = await open(partial, "wx", 0o600);
    try {
      for (let offset = 0; offset < size;) {
        const { data } = await connection.call("transfer_read", { transferId, offset });
        const bytes = Buffer.from(data, "base64");
        if (bytes.length !== Math.min(size - offset, chunkSize)) {
          throw new BridgeError("INVALID_RESPONSE", "Unexpected download size.");
        }
        await out.writeFile(bytes);
        offset += bytes.length;
      }
    } finally {
      await out.close();
    }
    await rename(partial, target);
    partial = undefined;
    return { path: target, size };
  } finally {
    await connection.call("transfer_close", { transferId }).catch(() => {});
    if (partial) await unlink(partial).catch(() => {});
  }
}

export function invoke(config, tool, args, options) {
  return withBridge(config, async connection => {
    if (tool === "import_report") return importReport(connection, args.filename);
    const result = await connection.call(tool, args);
    if (tool === "export_session" || tool === "export_crash") return exportReport(connection, result);
    return result;
  }, options);
}
