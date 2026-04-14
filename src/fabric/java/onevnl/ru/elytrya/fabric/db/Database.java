package onevnl.ru.elytrya.fabric.db;

import onevnl.ru.elytrya.fabric.models.BoostyUser;

import java.util.List;
import java.util.UUID;

public interface Database {
    void connect();

    void disconnect();

    void saveLink(UUID uuid, String playerName, String boostyName, String levelName);

    String getBoostyName(UUID uuid);

    boolean isBoostyNameLinked(String boostyName);

    List<BoostyUser> getAllUsers();

    void removeLink(UUID uuid);

    void updateLevel(UUID uuid, String levelName);

    int getActiveSubscribersCount();

    BoostyUser getUser(UUID uuid);
}
