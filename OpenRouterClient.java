package dev.kingdomsai.bridge.ai;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.kingdomsai.bridge.Log;
import dev.kingdomsai.bridge.config.BridgeConfig;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Async OpenRouter chat-completions client (OpenAI-compatible endpoint).
 * Never blocks the server thread, bounds concurrency, enforces a minimum interval,
 * and never logs the API key or request bodies.
 */
public final class OpenRouterClient {
    private final BridgeConfig cfg;
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    private final Semaphore slots;
    private final AtomicLong lastSentMs = new AtomicLong();

    public OpenRouterClient(BridgeConfig cfg) {
        this.cfg = cfg;
        this.slots = new Semaphore(cfg.maxConcurrentRequests);
    }

    public boolean ready() { return cfg.aiConfigured(); }

    /** Completes exceptionally (never blocks) when unconfigured, rate-limited, busy, offline, or malformed. */
    public CompletableFuture<String> complete(String system, String user) {
        if (!cfg.aiConfigured()) return CompletableFuture.failedFuture(new IllegalStateException("AI not configured"));
        long now = System.currentTimeMillis();
        long prev = lastSentMs.get();
        if (now - prev < cfg.minSecondsBetweenRequests * 1000L || !lastSentMs.compareAndSet(prev, now))
            return CompletableFuture.failedFuture(new IllegalStateException("rate limited"));
        if (!slots.tryAcquire()) return CompletableFuture.failedFuture(new IllegalStateException("too many requests in flight"));

        try {
            JsonObject body = new JsonObject();
            body.addProperty("model", cfg.model);
            body.addProperty("max_tokens", 400);
            JsonArray msgs = new JsonArray();
            msgs.add(msg("system", system));
            msgs.add(msg("user", user));
            body.add("messages", msgs);

            HttpRequest req = HttpRequest.newBuilder(URI.create(cfg.endpoint))
                    .timeout(Duration.ofSeconds(cfg.requestTimeoutSeconds))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + cfg.effectiveKey())
                    .header("X-Title", "Kingdoms AI Bridge")
                    .POST(HttpRequest.BodyPublishers.ofString(body.toString()))
                    .build();

            return http.sendAsync(req, HttpResponse.BodyHandlers.ofString())
                    .thenApply(OpenRouterClient::parse)
                    .whenComplete((r, t) -> slots.release());
        } catch (Throwable t) {
            slots.release();
            return CompletableFuture.failedFuture(new IllegalStateException("request build failed: " + t.getClass().getSimpleName()));
        }
    }

    private static JsonObject msg(String role, String content) {
        JsonObject o = new JsonObject();
        o.addProperty("role", role);
        o.addProperty("content", content);
        return o;
    }

    private static String parse(HttpResponse<String> r) {
        if (r.statusCode() == 429) throw new IllegalStateException("provider rate limit (429)");
        if (r.statusCode() / 100 != 2) throw new IllegalStateException("HTTP " + r.statusCode());
        try {
            JsonObject root = JsonParser.parseString(r.body()).getAsJsonObject();
            return root.getAsJsonArray("choices").get(0).getAsJsonObject()
                    .getAsJsonObject("message").get("content").getAsString();
        } catch (Exception e) {
            Log.dbg("malformed AI response: {}", e.getClass().getSimpleName());
            throw new IllegalStateException("malformed response");
        }
    }
}
