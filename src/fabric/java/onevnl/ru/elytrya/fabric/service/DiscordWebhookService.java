package onevnl.ru.elytrya.fabric.service;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import onevnl.ru.elytrya.fabric.BoostyBridgeFabric;
import onevnl.ru.elytrya.fabric.config.YamlConfig;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class DiscordWebhookService {
    private final HttpClient httpClient;
    private final boolean enabled;
    private final String webhookUrl;
    private final String embedColor;
    private final String messageTemplate;

    public DiscordWebhookService(HttpClient httpClient, YamlConfig config) {
        this.httpClient = httpClient;
        this.enabled = config.getBoolean("discord.enabled", false);
        this.webhookUrl = config.getString("discord.webhook_url", "");
        this.embedColor = config.getString("discord.embed_color", "#ff8c00");
        this.messageTemplate = config.getString("discord.message", "Player **{player}** has linked Boosty level **{level}**!");
    }

    public void sendWebhook(String playerName, String levelName) {
        if (!enabled || webhookUrl == null || webhookUrl.isBlank()) {
            return;
        }
        if (levelName == null || "none".equalsIgnoreCase(levelName)) {
            return;
        }

        String content = messageTemplate.replace("{player}", playerName).replace("{level}", levelName);
        JsonObject embed = new JsonObject();
        embed.addProperty("description", content);
        try {
            embed.addProperty("color", Integer.parseInt(embedColor.replace("#", ""), 16));
        } catch (Exception e) {
            embed.addProperty("color", 16747520);
        }

        JsonArray embeds = new JsonArray();
        embeds.add(embed);
        JsonObject payload = new JsonObject();
        payload.add("embeds", embeds);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(webhookUrl))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(payload.toString()))
                .build();

        httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString()).thenAccept(response -> {
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                BoostyBridgeFabric.LOGGER.warn("Failed to send Discord webhook. code={}, body={}", response.statusCode(), response.body());
            }
        }).exceptionally(ex -> {
            BoostyBridgeFabric.LOGGER.warn("Discord webhook error", ex);
            return null;
        });
    }
}
