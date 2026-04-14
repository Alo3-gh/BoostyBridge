package onevnl.ru.elytrya.fabric.db;

import onevnl.ru.elytrya.fabric.BoostyBridgeFabric;
import onevnl.ru.elytrya.fabric.config.YamlConfig;

import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.UUID;

public class MySqlDatabase extends AbstractDatabase {
    private final YamlConfig config;

    public MySqlDatabase(YamlConfig config) {
        this.config = config;
    }

    @Override
    public void connect() {
        try {
            String host = config.getString("database.mysql.host", "127.0.0.1");
            int port = (int) config.getLong("database.mysql.port", 3306);
            String database = config.getString("database.mysql.database", "boosty");
            String username = config.getString("database.mysql.username", "root");
            String password = config.getString("database.mysql.password", "password");

            String url = "jdbc:mysql://" + host + ":" + port + "/" + database + "?autoReconnect=true&useSSL=false";
            connection = DriverManager.getConnection(url, username, password);
            createTable();
        } catch (Exception e) {
            BoostyBridgeFabric.LOGGER.error("Failed to connect MySQL", e);
        }
    }

    @Override
    public void saveLink(UUID uuid, String playerName, String boostyName, String levelName) {
        String sql = "INSERT INTO boosty_links (uuid, player_name, boosty_name, level_name) VALUES (?, ?, ?, ?) ON DUPLICATE KEY UPDATE player_name = ?, boosty_name = ?, level_name = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, uuid.toString());
            statement.setString(2, playerName);
            statement.setString(3, boostyName);
            statement.setString(4, levelName);
            statement.setString(5, playerName);
            statement.setString(6, boostyName);
            statement.setString(7, levelName);
            statement.executeUpdate();
        } catch (SQLException e) {
            BoostyBridgeFabric.LOGGER.error("Failed to upsert MySQL link", e);
        }
    }
}
