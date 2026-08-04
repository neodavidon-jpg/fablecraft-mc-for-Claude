package ru.fablecraft.connector.db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.UUID;

public class StatsRepository {

    private final DatabaseManager dbManager;

    public StatsRepository(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    public void upsertStats(UUID playerUuid, long playtime, double balance, int kills, int deaths, int blocksPlaced, int blocksBroken) {
        String sql = "UPDATE public.players SET playtime = ?, kills = ?, deaths = ? WHERE minecraft_uuid = ?";

        dbManager.getConnection().ifPresent(conn -> {
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setLong(1, playtime);
                stmt.setInt(2, kills);
                stmt.setInt(3, deaths);
                stmt.setObject(4, playerUuid);
                stmt.executeUpdate();
            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                closeQuietly(conn);
            }
        });
    }

    private void closeQuietly(Connection conn) {
        try {
            if (conn != null && !conn.isClosed()) {
                conn.close();
            }
        } catch (SQLException ignored) {}
    }
}
