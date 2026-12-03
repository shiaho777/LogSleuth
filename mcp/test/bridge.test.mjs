import assert from "node:assert/strict";
import { mkdtemp, mkdir, readFile, rm, symlink, writeFile } from "node:fs/promises";
import { tmpdir } from "node:os";
import { join } from "node:path";
import { fileURLToPath } from "node:url";
import { once } from "node:events";
import { createServer } from "node:http";
import { test } from "node:test";
import { Client } from "@modelcontextprotocol/client";
import { StdioClientTransport } from "@modelcontextprotocol/client/stdio";

const taskDir = await mkdtemp(join(tmpdir(), "logsleuth-mcp-"));
process.env.XDG_CONFIG_HOME = taskDir;
const { invoke, transferDirectory } = await import("../bridge.mjs");

test("the console exposes typed tools to both MCP protocol eras", async () => {
  delete process.env.LOGSLEUTH_MCP_URL;
  for (const mode of ["legacy", "auto"]) {
    const transport = new StdioClientTransport({
      command: process.execPath,
      args: [fileURLToPath(new URL("../cli.mjs", import.meta.url)), "serve"],
      env: { ...process.env },
    });
    const client = new Client({ name: "test", version: "1.0.0" }, { versionNegotiation: { mode } });
    try {
      await client.connect(transport);
      assert.equal(client.getProtocolEra(), mode === "legacy" ? "legacy" : "modern");
      const { tools } = await client.listTools();
      assert.ok(tools.length >= 40);
      assert.ok(tools.find(tool => tool.name === "search_logs").annotations.readOnlyHint);
      assert.ok(tools.find(tool => tool.name === "delete_session").annotations.destructiveHint);
      const response = await client.callTool({ name: "status", arguments: {} });
      assert.ok(response.isError);
      assert.match(response.content[0].text, /CONNECTION_URL_REQUIRED/);
    } finally {
      await client.close();
    }
  }
});

test("stdio accepts only a local connection URL", async () => {
  await assert.rejects(invoke("https://example.invalid/mcp", "status", {}), { code: "INVALID_URL" });
  await assert.rejects(invoke("http://127.0.0.1:47137/mcp", "status", {}), { code: "INVALID_URL" });
});

test("exchange reports through the local HTTP transport and confine file access", async () => {
  const contents = Buffer.from("example logs\n".repeat(4_000));
  let received = 0;
  let uploaded = Buffer.alloc(0);
  const path = "/mcp/12345678-1234-4234-a234-123456789abc";
  const server = createServer(async (request, response) => {
    if (request.url !== path) {
      response.writeHead(404).end();
      return;
    }
    const chunks = [];
    for await (const chunk of request) chunks.push(chunk);
    const rpc = JSON.parse(Buffer.concat(chunks).toString("utf8"));
    if (rpc.method === "notifications/initialized") {
      response.writeHead(202).end();
      return;
    }
    function reply(result) {
      response.writeHead(200, { "Content-Type": "application/json" })
        .end(JSON.stringify({ jsonrpc: "2.0", id: rpc.id, result }));
    }
    if (rpc.method === "initialize") {
      reply({ protocolVersion: rpc.params.protocolVersion });
      return;
    }
    assert.equal(rpc.method, "tools/call");
    received++;
    const { name, arguments: args } = rpc.params;
    const result = {
      status: () => ({ live: true }),
      export_session: () => ({ transferId: "1", filename: "example.txt", size: contents.length }),
      transfer_read: () => ({ data: contents.subarray(args.offset, args.offset + 32_768).toString("base64") }),
      transfer_begin: () => ({ transferId: "2" }),
      transfer_write: () => {
        assert.equal(uploaded.length, args.offset);
        uploaded = Buffer.concat([uploaded, Buffer.from(args.data, "base64")]);
        return { offset: uploaded.length };
      },
      transfer_commit: () => ({ sessionId: "9" }),
      transfer_close: () => ({}),
    }[name]();
    reply({ content: [{ type: "text", text: JSON.stringify(result) }], structuredContent: result });
  });
  server.listen(0, "127.0.0.1");
  await once(server, "listening");
  const port = server.address().port;
  const config = "http://127.0.0.1:" + port + path;
  try {
    await assert.rejects(invoke(config.replace("789abc", "000000"), "status", {}), { code: "URL_EXPIRED" });
    assert.equal(received, 0);
    assert.deepEqual(await invoke(config, "status", {}), { live: true });
    const exportResult = await invoke(config, "export_session", { sessionId: "1" });
    assert.deepEqual(await readFile(exportResult.path), contents);
    await mkdir(transferDirectory, { recursive: true });
    await writeFile(join(transferDirectory, "input.txt"), contents);
    await symlink(exportResult.path, join(transferDirectory, "linked.txt"));
    await assert.rejects(invoke(config, "import_report", { filename: "../input.txt" }), { code: "INVALID_FILENAME" });
    await assert.rejects(invoke(config, "import_report", { filename: "linked.txt" }), { code: "FILE_UNAVAILABLE" });
    assert.deepEqual(await invoke(config, "import_report", { filename: "input.txt" }), { sessionId: "9" });
    assert.deepEqual(uploaded, contents);
  } finally {
    server.closeAllConnections();
    server.close();
  }
});

test.after(async () => rm(taskDir, { recursive: true, force: true }));
