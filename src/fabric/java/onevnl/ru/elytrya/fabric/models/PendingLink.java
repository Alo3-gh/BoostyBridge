package onevnl.ru.elytrya.fabric.models;

public record PendingLink(String boostyName, String email, String levelName, long expiresAtMillis) {
    public boolean isExpired(long nowMillis) {
        return nowMillis > expiresAtMillis;
    }
}
