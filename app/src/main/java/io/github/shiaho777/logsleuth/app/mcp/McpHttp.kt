package io.github.shiaho777.logsleuth.app.mcp

import java.io.BufferedInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.EOFException
import java.net.Socket
import java.util.Locale
import org.json.JSONException
import org.json.JSONObject
import org.json.JSONTokener

internal const val MCP_PROTOCOL = "2025-11-25"
internal val mcpProtocols = setOf("2025-03-26", "2025-06-18", MCP_PROTOCOL)

private class HttpFailure(val status: Int) : Exception()

internal suspend fun serveMcpHttp(socket: Socket, path: String, dispatch: suspend (JSONObject) -> JSONObject?) {
    val input = DataInputStream(BufferedInputStream(socket.getInputStream()))
    val host = "127.0.0.1:${socket.localPort}"
    var body: ByteArray? = null
    val status = try {
        val request = input.line(2048).split(' ')
        if (request.size != 3 || request[2] != "HTTP/1.1") throw HttpFailure(400)
        val headers = mutableMapOf<String, String>()
        var remaining = 8192
        while (true) {
            val line = input.line(remaining)
            if (line.isEmpty()) break
            remaining -= line.length + 2
            val separator = line.indexOf(':')
            if (separator <= 0) throw HttpFailure(400)
            val name = line.substring(0, separator).lowercase(Locale.ROOT)
            if (!name.matches(HEADER_NAME) || headers.put(name, line.substring(separator + 1).trim()) != null) {
                throw HttpFailure(400)
            }
        }
        if (headers["host"] != host || headers["origin"]?.let { it != "http://$host" } == true) throw HttpFailure(403)
        if (request[1] != path) throw HttpFailure(404)
        if (request[0] != "POST") throw HttpFailure(405)
        if (!headers["content-type"].orEmpty().substringBefore(';').trim().equals("application/json", true)) throw HttpFailure(415)
        if (headers["mcp-protocol-version"]?.let { it !in mcpProtocols } == true) throw HttpFailure(400)
        val payload = input.payload(headers)
        val message = try {
            val parser = JSONTokener(payload.toString(Charsets.UTF_8))
            val value = parser.nextValue()
            if (parser.nextClean() != '\u0000') throw JSONException("Trailing data")
            value as? JSONObject ?: run {
                body = rpcError(JSONObject.NULL, -32600, "Invalid JSON-RPC request.").toString().toByteArray()
                throw HttpFailure(400)
            }
        } catch (_: JSONException) {
            body = rpcError(JSONObject.NULL, -32700, "Invalid JSON.").toString().toByteArray()
            throw HttpFailure(400)
        }
        body = dispatch(message)?.toString()?.toByteArray()
        if (body == null) 202 else 200
    } catch (failure: HttpFailure) {
        failure.status
    }
    val reason = when (status) {
        200 -> "OK"
        202 -> "Accepted"
        403 -> "Forbidden"
        404 -> "Not Found"
        405 -> "Method Not Allowed"
        413 -> "Content Too Large"
        415 -> "Unsupported Media Type"
        else -> "Bad Request"
    }
    val output = socket.getOutputStream()
    val headers = buildString {
        append("HTTP/1.1 $status $reason\r\nConnection: close\r\nCache-Control: no-store\r\n")
        if (status == 405) append("Allow: POST\r\n")
        if (body != null) append("Content-Type: application/json\r\n")
        append("Content-Length: ${body?.size ?: 0}\r\n\r\n")
    }
    output.write(headers.toByteArray(Charsets.US_ASCII))
    body?.let(output::write)
    output.flush()
}

private val HEADER_NAME = Regex("[a-z0-9!#$%&'*+.^_`|~-]+")
private const val MAX_BODY = 65536

private fun DataInputStream.line(limit: Int): String {
    val result = StringBuilder()
    while (result.length <= limit) {
        when (val byte = read()) {
            -1 -> throw EOFException()
            13 -> {
                if (read() != 10) throw HttpFailure(400)
                return result.toString()
            }
            in 32..126 -> result.append(byte.toChar())
            else -> throw HttpFailure(400)
        }
    }
    throw HttpFailure(400)
}

private fun DataInputStream.payload(headers: Map<String, String>): ByteArray {
    val encoding = headers["transfer-encoding"]
    if (encoding == null) {
        val length = headers["content-length"]?.toLongOrNull() ?: throw HttpFailure(400)
        if (length !in 0..MAX_BODY.toLong()) throw HttpFailure(413)
        return ByteArray(length.toInt()).also(::readFully)
    }
    if (!encoding.equals("chunked", true) || headers.containsKey("content-length")) throw HttpFailure(400)
    val bytes = ByteArrayOutputStream()
    while (true) {
        val size = line(80).substringBefore(';').toLongOrNull(16) ?: throw HttpFailure(400)
        if (size !in 0..(MAX_BODY - bytes.size()).toLong()) throw HttpFailure(413)
        if (size > 0) bytes.write(ByteArray(size.toInt()).also(::readFully))
        if (line(0).isNotEmpty()) throw HttpFailure(400)
        if (size == 0L) return bytes.toByteArray()
    }
}

internal fun rpcError(id: Any, code: Int, message: String) =
    json("jsonrpc" to "2.0", "id" to id, "error" to json("code" to code, "message" to message))
