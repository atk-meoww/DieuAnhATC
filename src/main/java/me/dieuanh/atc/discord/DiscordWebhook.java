package me.dieuanh.atc.discord;

import me.dieuanh.atc.DieuAnhATC;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;

public class DiscordWebhook {
    private final HttpClient httpClient;
    private final String webhookUrl;
    private final DieuAnhATC plugin;

    public DiscordWebhook(DieuAnhATC plugin, String webhookUrl) {
        this.plugin = plugin;
        this.webhookUrl = webhookUrl;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    /**
     * Send a Discord embed asynchronously.
     *
     * @param title       the embed title
     * @param description the embed description
     * @param color       the embed color as decimal integer (e.g. 0xFF0000 for red)
     * @param fields      map of field name -> value pairs
     */
    public CompletableFuture<Void> sendEmbed(String title, String description, int color, Map<String, String> fields) {
        String json = buildPayload(title, description, color, fields);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(webhookUrl))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .timeout(Duration.ofSeconds(15))
                .build();

        return httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenAccept(response -> {
                    int status = response.statusCode();
                    if (status == 429) {
                        plugin.getLogger().warning("Discord webhook rate limited. Status: " + status);
                    } else if (status < 200 || status >= 300) {
                        plugin.getLogger().warning("Discord webhook returned status " + status + ": " + response.body());
                    }
                })
                .exceptionally(ex -> {
                    plugin.getLogger().log(Level.WARNING, "Failed to send Discord webhook", ex);
                    return null;
                });
    }

    /**
     * Build the JSON payload for a Discord webhook embed.
     */
    private String buildPayload(String title, String description, int color, Map<String, String> fields) {
        StringBuilder fieldsJson = new StringBuilder();
        if (fields != null && !fields.isEmpty()) {
            boolean first = true;
            for (Map.Entry<String, String> entry : fields.entrySet()) {
                if (!first) fieldsJson.append(",");
                fieldsJson.append("{")
                        .append("\"name\":").append(escapeJson(entry.getKey())).append(",")
                        .append("\"value\":").append(escapeJson(entry.getValue())).append(",")
                        .append("\"inline\":true")
                        .append("}");
                first = false;
            }
        }

        return """
            {
                "embeds": [{
                    "title": %s,
                    "description": %s,
                    "color": %d,
                    "fields": [%s],
                    "footer": {
                        "text": "DieuAnh ATC | Anti-Cheat System"
                    },
                    "timestamp": "%s"
                }]
            }
            """.formatted(
                escapeJson(title),
                escapeJson(description),
                color,
                fieldsJson.toString(),
                java.time.Instant.now().toString()
        );
    }

    /**
     * Escape a string for JSON encoding.
     *
     * @param value the raw string
     * @return the JSON-quoted and escaped string
     */
    private String escapeJson(String value) {
        if (value == null) return "null";
        StringBuilder sb = new StringBuilder("\"");
        for (char c : value.toCharArray()) {
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        sb.append("\"");
        return sb.toString();
    }

    /**
     * Get the webhook URL.
     */
    public String getWebhookUrl() {
        return webhookUrl;
    }
}


