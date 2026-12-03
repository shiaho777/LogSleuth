package io.github.shiaho777.logsleuth.app.mcp

import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Test

class McpHttpTest {
    private fun exchange(
        method: String,
        path: String = "/mcp/test",
        origin: String? = null,
        payload: String = "",
        chunked: Boolean = false,
    ): String =
        runBlocking(Dispatchers.IO) {
            val host = InetAddress.getByName("127.0.0.1")
            ServerSocket(0, 1, host).use { server ->
                val serving = async {
                    server.accept().use { socket ->
                        serveMcpHttp(socket, "/mcp/test") { rpc ->
                            if (rpc.has("id")) json("result" to "ok") else null
                        }
                    }
                }
                val response = Socket(host, server.localPort).use { socket ->
                    socket.soTimeout = 5000
                    val request = buildString {
                        append("$method $path HTTP/1.1\r\nHost: 127.0.0.1:${server.localPort}\r\n")
                        if (origin != null) append("Origin: $origin\r\n")
                        append("Content-Type: application/json\r\n")
                        val size = payload.toByteArray().size
                        if (chunked) {
                            append("Transfer-Encoding: chunked\r\n\r\n${size.toString(16)}\r\n$payload\r\n0\r\n\r\n")
                        } else {
                            append("Content-Length: $size\r\n\r\n$payload")
                        }
                    }
                    socket.getOutputStream().write(request.toByteArray())
                    socket.getInputStream().bufferedReader().readText()
                }
                serving.await()
                response
            }
        }

    @Test fun callsAndNotificationsUseDifferentHttpResponses() {
        assertTrue(exchange("POST", payload = """{"id":1}""").startsWith("HTTP/1.1 200"))
        assertTrue(exchange("POST", payload = """{"method":"notifications/initialized"}""").startsWith("HTTP/1.1 202"))
    }

    @Test fun readsChunkedBodiesAndRejectsMultipleMessagesInOnePost() {
        assertTrue(exchange("POST", payload = """{"id":1}""", chunked = true).startsWith("HTTP/1.1 200"))
        assertTrue(exchange("POST", payload = """{"id":1}{"id":2}""").contains("-32700"))
        assertTrue(exchange("POST", payload = "[]").contains("-32600"))
    }

    @Test fun requestsRequireTheCurrentPathAndALocalOrigin() {
        assertTrue(exchange("POST", path = "/mcp/old").startsWith("HTTP/1.1 404"))
        assertTrue(exchange("POST", origin = "https://example.invalid").startsWith("HTTP/1.1 403"))
        assertTrue(exchange("GET").startsWith("HTTP/1.1 405"))
    }
}
