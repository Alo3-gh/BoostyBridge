package onevnl.ru.elytrya.fabric.api;

import com.google.gson.JsonObject;
import onevnl.ru.elytrya.fabric.BoostyBridgeFabric;
import onevnl.ru.elytrya.fabric.config.YamlConfig;

import java.net.URI;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CompletableFuture;

public class AuthManager {
    private final HttpClient httpClient;
    private final com.google.gson.Gson gson;
    private final YamlConfig config;

    private String accessToken;
    private String refreshToken;
    private String clientId;
    private long expiresAt;

    public AuthManager(HttpClient httpClient, com.google.gson.Gson gson, YamlConfig config) {
        this.httpClient = httpClient;
        this.gson = gson;
        this.config = config;
        loadAuth();
    }

    private void loadAuth() {
        String authData = config.getString("auth.auth_data", "");
        this.clientId = config.getString("auth.client_id", "");

        if (authData == null || authData.isBlank()) {
            return;
        }

        try {
            String decoded = URLDecoder.decode(authData, StandardCharsets.UTF_8);
            JsonObject data = gson.fromJson(decoded, JsonObject.class);
            if (data.has("accessToken")) {
                this.accessToken = data.get("accessToken").getAsString();
            }
            if (data.has("refreshToken")) {
                this.refreshToken = data.get("refreshToken").getAsString();
            }
            if (data.has("expiresAt")) {
                this.expiresAt = data.get("expiresAt").getAsLong();
            }
        } catch (Exception e) {
            BoostyBridgeFabric.LOGGER.error("Failed to parse auth.auth_data", e);
        }
    }

    private void saveAuth() {
        JsonObject data = new JsonObject();
        data.addProperty("accessToken", accessToken);
        data.addProperty("refreshToken", refreshToken);
        data.addProperty("expiresAt", expiresAt);
        data.addProperty("isNewUser", false);
        String encoded = URLEncoder.encode(gson.toJson(data), StandardCharsets.UTF_8);

        config.set("auth.auth_data", encoded);
        config.set("auth.client_id", clientId);
        try {
            config.save();
        } catch (Exception e) {
            BoostyBridgeFabric.LOGGER.error("Failed to save auth data to config", e);
        }
    }

    public CompletableFuture<Void> checkAndRefreshToken() {
        if (accessToken == null || accessToken.isBlank()) {
            BoostyBridgeFabric.LOGGER.error("Token is missing in config.yml");
            return CompletableFuture.completedFuture(null);
        }

        long nowMs = System.currentTimeMillis();
        if (expiresAt - nowMs > 21600000L) {
            return CompletableFuture.completedFuture(null);
        }

        if (clientId == null || clientId.isBlank()) {
            BoostyBridgeFabric.LOGGER.error("Client ID is missing in config.yml");
            return CompletableFuture.completedFuture(null);
        }

        String payload = "device_id=" + clientId
                + "&device_os=web"
                + "&grant_type=refresh_token"
                + "&refresh_token=" + refreshToken;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://api.boosty.to/oauth/token/"))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .header("Authorization", "Bearer " + accessToken)
                .header("User-Agent", "Mozilla/5.0")
                .POST(HttpRequest.BodyPublishers.ofString(payload))
                .build();

        return httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString()).thenAccept(response -> {
            if (response.statusCode() == 200) {
                JsonObject data = gson.fromJson(response.body(), JsonObject.class);
                this.accessToken = data.get("access_token").getAsString();
                this.refreshToken = data.get("refresh_token").getAsString();
                this.expiresAt = System.currentTimeMillis() + 604800000L;
                saveAuth();
                return;
            }

            if (response.statusCode() == 401 || response.statusCode() == 403) {
                BoostyBridgeFabric.LOGGER.error("Boosty token is invalid (401/403)");
                return;
            }

            BoostyBridgeFabric.LOGGER.warn("Failed to refresh token. Code={}", response.statusCode());
        });
    }

    public String getAccessToken() {
        return accessToken;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public String getClientId() {
        return clientId;
    }

    public long getExpiresAt() {
        return expiresAt;
    }
}
