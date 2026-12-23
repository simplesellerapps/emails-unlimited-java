package com.emailingunlimited;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.StringJoiner;
import java.util.UUID;
import javax.net.ssl.SSLException;

public final class Client {
    private static final ObjectMapper JSON = new ObjectMapper();
    private final String apiKey;
    private final URI origin;
    private final HttpClient http = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(5)).followRedirects(HttpClient.Redirect.NEVER).build();
    private final Contacts contacts = new Contacts(this);

    public Client() {
        this(System.getenv("PLATFORM_API_KEY"),
             System.getenv().getOrDefault("PLATFORM_API_BASE_URL", "https://emailingunlimited.com"));
    }

    public Client(String apiKey, String baseUrl) {
        this.apiKey = header(apiKey);
        origin = URI.create(baseUrl);
        boolean local = "http".equals(origin.getScheme()) && origin.getHost() != null
            && Set.of("127.0.0.1", "[::1]", "localhost").contains(origin.getHost());
        if ((!local && !"https".equals(origin.getScheme())) || origin.getHost() == null
                || origin.getUserInfo() != null || origin.getQuery() != null || origin.getFragment() != null
                || !Set.of("", "/").contains(origin.getPath())) {
            throw new IllegalArgumentException("Expected an HTTPS origin or loopback HTTP origin");
        }
    }

    public Contacts contacts() { return contacts; }

    private static String header(String value) {
        if (value == null || !value.matches("[!-~]+")) {
            throw new IllegalArgumentException("A nonempty key without whitespace or control characters is required");
        }
        return value;
    }

    public JsonNode call(String operation, Map<String, ?> input) {
        return call(operation, input, null);
    }

    public JsonNode call(String operation, Map<String, ?> input, String idempotencyKey) {
        Routes route = Routes.ALL.get(operation);
        if (route == null) throw new IllegalArgumentException("Unknown API operation");
        var fields = new LinkedHashMap<>(input);
        String path = route.path();
        if (path.contains("{id}")) {
            Object id = fields.remove("id");
            if (id == null || !id.toString().matches("[a-zA-Z0-9_-]+")) {
                throw new IllegalArgumentException("Invalid or missing id");
            }
            path = path.replace("{id}", id.toString());
        }

        var builder = HttpRequest.newBuilder().timeout(Duration.ofSeconds(30))
            .header("Authorization", "Bearer " + apiKey)
            .header("Api-Version", Routes.VERSION)
            .header("User-Agent", "platform-java/0.2.0 (Java " + Runtime.version() + ")")
            .header("Accept", "application/json, application/problem+json");
        String key = null;
        if (route.method().equals("POST")) {
            key = idempotencyKey == null ? UUID.randomUUID().toString() : header(idempotencyKey);
            builder.header("Idempotency-Key", key).header("Content-Type", "application/json");
            try {
                builder.POST(HttpRequest.BodyPublishers.ofByteArray(JSON.writeValueAsBytes(fields)));
            } catch (IOException e) {
                throw new IllegalArgumentException("Cannot serialize API input", e);
            }
        } else {
            var query = new StringJoiner("&");
            fields.forEach((name, value) -> {
                if (value != null) query.add(URLEncoder.encode(name, StandardCharsets.UTF_8) + "="
                    + URLEncoder.encode(value.toString(), StandardCharsets.UTF_8));
            });
            if (query.length() > 0) path += "?" + query;
        }
        try {
            return execute(builder.uri(origin.resolve(path)).build(), operation, key, fields.containsKey("properties"));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ApiException(0, "interrupted", null, key, null, e);
        }
    }

    private JsonNode execute(HttpRequest request, String operation, String key, boolean sentProperties) throws InterruptedException {
        for (int attempt = 0; ; attempt++) {
            HttpResponse<String> response;
            try {
                response = http.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            } catch (IOException e) {
                if (attempt == 2 || e instanceof SSLException) {
                    throw new ApiException(0, "connection_error", null, key, null, e);
                }
                Thread.sleep(500L << attempt);
                continue;
            }

            int status = response.statusCode();
            JsonNode payload;
            try {
                payload = JSON.readTree(response.body());
            } catch (IOException e) {
                payload = JSON.createObjectNode();
            }
            if (status >= 200 && status < 300) {
                if (payload == null || !payload.path("ok").asBoolean()
                        || !operation.equals(payload.path("operation").asText()) || !payload.has("data")) {
                    throw new ApiException(status, "invalid_response", null, key, null, null);
                }
                if (operation.equals("contacts.create") && sentProperties && !payload.path("data").path("properties").isObject())
                    throw new ApiException(status, "missing_properties", "Server did not return contact properties", key, null, null);
                return payload.get("data");
            }

            Long delay = retryAfter(response.headers().firstValue("Retry-After").orElse(null));
            if (attempt == 2 || (status != 429 && status < 500) || (delay != null && delay > 30)) {
                if (payload == null) payload = JSON.createObjectNode();
                throw new ApiException(status, payload.path("code").asText("http_error"),
                    payload.path("detail").asText(null), key, delay, null);
            }
            Thread.sleep(delay == null ? 500L << attempt : delay * 1000L);
        }
    }

    private static Long retryAfter(String value) {
        if (value == null) return null;
        try {
            if (value.matches("[0-9]+")) return Long.parseLong(value);
            var time = ZonedDateTime.parse(value, DateTimeFormatter.RFC_1123_DATE_TIME).toInstant();
            return Math.max(0, time.getEpochSecond() - Instant.now().getEpochSecond());
        } catch (NumberFormatException | DateTimeParseException e) {
            return null;
        }
    }
}
