package onevnl.ru.elytrya.fabric.api;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import onevnl.ru.elytrya.fabric.BoostyBridgeFabric;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class BlogManager {
    private final HttpClient httpClient;
    private final com.google.gson.Gson gson;
    private final AuthManager authManager;
    private String blogHref;

    public BlogManager(HttpClient httpClient, com.google.gson.Gson gson, AuthManager authManager) {
        this.httpClient = httpClient;
        this.gson = gson;
        this.authManager = authManager;
    }

    public CompletableFuture<String> getBlogHref() {
        if (blogHref != null) {
            return CompletableFuture.completedFuture(blogHref);
        }

        JsonObject cookieData = new JsonObject();
        cookieData.addProperty("accessToken", authManager.getAccessToken());
        cookieData.addProperty("refreshToken", authManager.getRefreshToken());
        cookieData.addProperty("expiresAt", String.valueOf(authManager.getExpiresAt()));
        cookieData.addProperty("isEmptyUser", "0");
        cookieData.addProperty("redirectAppId", "web");
        cookieData.addProperty("_clientId", authManager.getClientId());

        String encodedCookie = URLEncoder.encode(gson.toJson(cookieData), StandardCharsets.UTF_8).replace("+", "%20");

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://boosty.to"))
                .header("Cookie", "auth=" + encodedCookie)
                .header("Authorization", "Bearer " + authManager.getAccessToken())
                .header("User-Agent", "Mozilla/5.0")
                .GET()
                .build();

        return httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString()).thenApply(response -> {
            Pattern pattern = Pattern.compile("data-test-id=\"MAINFEED:ownBlogButton\"[^>]*href=\"([^\"]+)\"");
            Matcher matcher = pattern.matcher(response.body());
            if (!matcher.find()) {
                return null;
            }
            String href = matcher.group(1);
            if (href.startsWith("/")) {
                href = href.substring(1);
            }
            blogHref = href;
            return blogHref;
        });
    }

    public CompletableFuture<JsonObject> getBlogStats() {
        return getBlogHref().thenCompose(href -> {
            if (href == null) {
                return CompletableFuture.completedFuture(null);
            }

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://api.boosty.to/v1/blog/stat/" + href + "/current"))
                    .header("Authorization", "Bearer " + authManager.getAccessToken())
                    .header("X-Currency", "RUB")
                    .header("X-Locale", "ru_RU")
                    .header("X-App", "web")
                    .GET()
                    .build();

            return httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString()).thenApply(response -> {
                if (response.statusCode() == 200) {
                    return gson.fromJson(response.body(), JsonObject.class);
                }
                return null;
            });
        });
    }

    private CompletableFuture<JsonObject> searchSubscriber(String href, String targetName, int offset, int limit) {
        String url = "https://api.boosty.to/v1/blog/" + href + "/subscribers?limit=" + limit + "&offset=" + offset;
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Authorization", "Bearer " + authManager.getAccessToken())
                .header("X-App", "web")
                .GET()
                .build();

        return httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString()).thenCompose(response -> {
            if (response.statusCode() != 200) {
                return CompletableFuture.completedFuture(null);
            }
            JsonObject json = gson.fromJson(response.body(), JsonObject.class);
            if (!json.has("data")) {
                return CompletableFuture.completedFuture(null);
            }
            JsonArray data = json.getAsJsonArray("data");
            if (data.isEmpty()) {
                return CompletableFuture.completedFuture(null);
            }

            for (JsonElement element : data) {
                JsonObject sub = element.getAsJsonObject();
                if (sub.has("name") && targetName.equalsIgnoreCase(sub.get("name").getAsString())) {
                    return CompletableFuture.completedFuture(sub);
                }
            }
            return searchSubscriber(href, targetName, offset + limit, limit);
        });
    }

    public CompletableFuture<JsonObject> getSubscriberData(String name) {
        return getBlogHref().thenCompose(href -> {
            if (href == null) {
                return CompletableFuture.completedFuture(null);
            }
            return searchSubscriber(href, name, 0, 50);
        });
    }

    private CompletableFuture<Void> fetchAllSubscribers(String href, int offset, int limit, Map<String, String> result) {
        String url = "https://api.boosty.to/v1/blog/" + href + "/subscribers?limit=" + limit + "&offset=" + offset;
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Authorization", "Bearer " + authManager.getAccessToken())
                .header("X-App", "web")
                .GET()
                .build();

        return httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString()).thenCompose(response -> {
            if (response.statusCode() != 200) {
                return CompletableFuture.completedFuture(null);
            }
            JsonObject json = gson.fromJson(response.body(), JsonObject.class);
            if (!json.has("data")) {
                return CompletableFuture.completedFuture(null);
            }
            JsonArray data = json.getAsJsonArray("data");
            if (data.isEmpty()) {
                return CompletableFuture.completedFuture(null);
            }

            for (JsonElement element : data) {
                JsonObject sub = element.getAsJsonObject();
                if (!sub.has("name")) {
                    continue;
                }
                String subName = sub.get("name").getAsString().toLowerCase();
                String levelName = "none";
                if (sub.has("level") && !sub.get("level").isJsonNull()) {
                    JsonObject levelObj = sub.getAsJsonObject("level");
                    if (levelObj.has("name") && !levelObj.get("name").isJsonNull()) {
                        levelName = levelObj.get("name").getAsString();
                    }
                }
                result.put(subName, levelName);
            }
            return fetchAllSubscribers(href, offset + limit, limit, result);
        });
    }

    public CompletableFuture<Map<String, String>> getAllSubscribersMap() {
        return getBlogHref().thenCompose(href -> {
            if (href == null) {
                return CompletableFuture.completedFuture(new ConcurrentHashMap<>());
            }
            Map<String, String> map = new ConcurrentHashMap<>();
            return fetchAllSubscribers(href, 0, 50, map).thenApply(v -> map);
        });
    }
}
