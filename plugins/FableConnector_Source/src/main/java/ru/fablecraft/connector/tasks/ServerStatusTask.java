package ru.fablecraft.connector.tasks;

import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitRunnable;
import ru.fablecraft.connector.FableConnectorPlugin;

import java.sql.Connection;
import java.sql.PreparedStatement;

public class ServerStatusTask extends BukkitRunnable {

    private final FableConnectorPlugin plugin;

    public ServerStatusTask(FableConnectorPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void run() {
        int onlinePlayers = Bukkit.getOnlinePlayers().size();
        int maxPlayers = Bukkit.getMaxPlayers();
        boolean isOnline = true;

        plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> {
            String sql = "UPDATE public.server_status SET is_online = ?, online_players = ?, max_players = ?, updated_at = now() WHERE id = 1";
            plugin.getDatabaseManager().getConnection().ifPresent(conn -> {
                try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                    stmt.setBoolean(1, isOnline);
                    stmt.setInt(2, onlinePlayers);
                    stmt.setInt(3, maxPlayers);
                    int updated = stmt.executeUpdate();
                    
                    if (updated == 0) {
                        String insertSql = "INSERT INTO public.server_status (id, is_online, online_players, max_players) VALUES (1, ?, ?, ?)";
                        try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                            insertStmt.setBoolean(1, isOnline);
                            insertStmt.setInt(2, onlinePlayers);
                            insertStmt.setInt(3, maxPlayers);
                            insertStmt.executeUpdate();
                        }
                    }
                } catch (Exception e) {
                    plugin.getLogger().severe("Failed to update server status: " + e.getMessage());
                }
            });
        });
    }
}
