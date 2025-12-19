package com.donutsmp.homesystem.database;

import com.donutsmp.homesystem.HomeSystem;
import com.donutsmp.homesystem.models.Home;
import org.bukkit.Location;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class DatabaseManager {

    private final HomeSystem plugin;
    private Connection connection;

    public DatabaseManager(HomeSystem plugin) {
        this.plugin = plugin;
    }

    public void initialize() {
        try {
            connection = DriverManager.getConnection("jdbc:sqlite:" + plugin.getDataFolder().getAbsolutePath() + "/homes.db");
            createTables();
            plugin.getLogger().info("Database connection established!");
        } catch (SQLException e) {
            plugin.getLogger().severe("Could not connect to database: " + e.getMessage());
        }
    }

    private void createTables() throws SQLException {
        String createHomesTable = "CREATE TABLE IF NOT EXISTS homes (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "player_uuid TEXT NOT NULL," +
                "name TEXT NOT NULL," +
                "world TEXT NOT NULL," +
                "x DOUBLE NOT NULL," +
                "y DOUBLE NOT NULL," +
                "z DOUBLE NOT NULL," +
                "yaw FLOAT NOT NULL," +
                "pitch FLOAT NOT NULL," +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "UNIQUE(player_uuid, name)" +
                ")";

        try (Statement stmt = connection.createStatement()) {
            stmt.execute(createHomesTable);
        }
    }

    public boolean createHome(UUID playerUuid, String name, Location location) {
        String sql = "INSERT INTO homes(player_uuid, name, world, x, y, z, yaw, pitch) VALUES(?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, playerUuid.toString());
            pstmt.setString(2, name);
            pstmt.setString(3, location.getWorld().getName());
            pstmt.setDouble(4, location.getX());
            pstmt.setDouble(5, location.getY());
            pstmt.setDouble(6, location.getZ());
            pstmt.setFloat(7, location.getYaw());
            pstmt.setFloat(8, location.getPitch());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            plugin.getLogger().warning("Error creating home: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteHome(UUID playerUuid, String name) {
        String sql = "DELETE FROM homes WHERE player_uuid = ? AND name = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, playerUuid.toString());
            pstmt.setString(2, name);

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            plugin.getLogger().warning("Error deleting home: " + e.getMessage());
            return false;
        }
    }

    public Home getHome(UUID playerUuid, String name) {
        String sql = "SELECT * FROM homes WHERE player_uuid = ? AND name = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, playerUuid.toString());
            pstmt.setString(2, name);

            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return new Home(
                        rs.getInt("id"),
                        UUID.fromString(rs.getString("player_uuid")),
                        rs.getString("name"),
                        rs.getString("world"),
                        rs.getDouble("x"),
                        rs.getDouble("y"),
                        rs.getDouble("z"),
                        rs.getFloat("yaw"),
                        rs.getFloat("pitch"),
                        rs.getTimestamp("created_at")
                );
            }
        } catch (SQLException e) {
            plugin.getLogger().warning("Error getting home: " + e.getMessage());
        }
        return null;
    }

    public List<Home> getHomes(UUID playerUuid) {
        List<Home> homes = new ArrayList<>();
        String sql = "SELECT * FROM homes WHERE player_uuid = ? ORDER BY created_at ASC";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, playerUuid.toString());

            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                homes.add(new Home(
                        rs.getInt("id"),
                        UUID.fromString(rs.getString("player_uuid")),
                        rs.getString("name"),
                        rs.getString("world"),
                        rs.getDouble("x"),
                        rs.getDouble("y"),
                        rs.getDouble("z"),
                        rs.getFloat("yaw"),
                        rs.getFloat("pitch"),
                        rs.getTimestamp("created_at")
                ));
            }
        } catch (SQLException e) {
            plugin.getLogger().warning("Error getting homes: " + e.getMessage());
        }
        return homes;
    }

    public int getHomeCount(UUID playerUuid) {
        String sql = "SELECT COUNT(*) FROM homes WHERE player_uuid = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, playerUuid.toString());

            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            plugin.getLogger().warning("Error getting home count: " + e.getMessage());
        }
        return 0;
    }

    public boolean homeExists(UUID playerUuid, String name) {
        String sql = "SELECT 1 FROM homes WHERE player_uuid = ? AND name = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, playerUuid.toString());
            pstmt.setString(2, name);

            ResultSet rs = pstmt.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            plugin.getLogger().warning("Error checking if home exists: " + e.getMessage());
            return false;
        }
    }



    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            plugin.getLogger().warning("Error closing database connection: " + e.getMessage());
        }
    }
}
