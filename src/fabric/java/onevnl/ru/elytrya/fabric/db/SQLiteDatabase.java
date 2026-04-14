package onevnl.ru.elytrya.fabric.db;

import net.fabricmc.loader.api.FabricLoader;
import onevnl.ru.elytrya.fabric.BoostyBridgeFabric;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.UUID;

public class SQLiteDatabase extends AbstractDatabase {
    @Override
    public void connect() {
        try {
            Path folder = FabricLoader.getInstance().getConfigDir().resolve("boostybridge").resolve("database");
            Files.createDirectories(folder);
            Path dbFile = folder.resolve("database.db");
            connection = DriverManager.getConnection("jdbc:sqlite:" + dbFile);
            createTable();
        } catch (Exception e) {
            BoostyBridgeFabric.LOGGER.error("Failed to connect SQLite", e);
        }
    }

    @Override
    public void saveLink(UUID uuid, String playerName, String boostyName, String levelName) {
        String sql = "REPLACE INTO boosty_links (uuid, player_name, boosty_name, level_name) VALUES (?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, uuid.toString());
            statement.setString(2, playerName);
            statement.setString(3, boostyName);
            statement.setString(4, levelName);
            statement.executeUpdate();
        } catch (SQLException e) {
            BoostyBridgeFabric.LOGGER.error("Failed to upsert SQLite link", e);
        }
    }
}
