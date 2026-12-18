package org.dromara.easyws.spring;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.security.cert.X509Certificate;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

public final class WsTestClient implements AutoCloseable {

    private static final JsonMapper MAPPER = JsonMapper.builder().build();

    private final BlockingQueue<String> messages = new LinkedBlockingQueue<>();
    private final StringBuilder buffer = new StringBuilder();
    private WebSocket socket;
    private volatile boolean closed;

    public void connect(URI uri) {
        connect(uri, Map.of(), false);
    }

    public void connect(URI uri, Map<String, String> headers, boolean trustAllTls) {
        HttpClient.Builder builder = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5));
        if (trustAllTls) {
            builder.sslContext(trustAll());
        }
        WebSocket.Builder socketBuilder = builder.build().newWebSocketBuilder();
        headers.forEach(socketBuilder::header);
        socket = socketBuilder.buildAsync(uri, new WebSocket.Listener() {
            @Override
            public void onOpen(WebSocket webSocket) {
                webSocket.request(1);
            }

            @Override
            public CompletionStage<?> onText(WebSocket webSocket, CharSequence data, boolean last) {
                buffer.append(data);
                if (last) {
                    messages.add(buffer.toString());
                    buffer.setLength(0);
                }
                webSocket.request(1);
                return null;
            }

            @Override
            public CompletionStage<?> onClose(WebSocket webSocket, int statusCode, String reason) {
                closed = true;
                return null;
            }

            @Override
            public void onError(WebSocket webSocket, Throwable error) {
                closed = true;
            }
        }).join();
    }

    public void send(String json) {
        socket.sendText(json, true).join();
    }

    public JsonNode awaitKind(String kind, Duration timeout) throws InterruptedException {
        long deadline = System.nanoTime() + timeout.toNanos();
        while (System.nanoTime() < deadline) {
            String raw = messages.poll(100, TimeUnit.MILLISECONDS);
            if (raw == null) {
                continue;
            }
            JsonNode node = MAPPER.readTree(raw);
            if (kind.equals(node.path("kind").asString())) {
                return node;
            }
        }
        throw new AssertionError("timed out waiting for kind " + kind);
    }

    public boolean awaitClosed(Duration timeout) throws InterruptedException {
        long deadline = System.nanoTime() + timeout.toNanos();
        while (System.nanoTime() < deadline) {
            if (closed || socket == null || socket.isOutputClosed()) {
                return true;
            }
            Thread.sleep(50);
        }
        return closed;
    }

    public boolean isClosed() {
        return closed;
    }

    @Override
    public void close() {
        if (socket != null && !socket.isOutputClosed()) {
            socket.sendClose(WebSocket.NORMAL_CLOSURE, "done").join();
        }
    }

    private static SSLContext trustAll() {
        try {
            SSLContext context = SSLContext.getInstance("TLS");
            context.init(null, new TrustManager[]{new X509TrustManager() {
                @Override
                public void checkClientTrusted(X509Certificate[] chain, String authType) {
                }

                @Override
                public void checkServerTrusted(X509Certificate[] chain, String authType) {
                }

                @Override
                public X509Certificate[] getAcceptedIssuers() {
                    return new X509Certificate[0];
                }
            }}, null);
            return context;
        } catch (Exception ex) {
            throw new IllegalStateException(ex);
        }
    }
}
