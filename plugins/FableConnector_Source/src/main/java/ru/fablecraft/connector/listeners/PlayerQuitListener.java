package ru.fablecraft.connector.listeners;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import ru.fablecraft.connector.FableConnectorPlugin;
import ru.fablecraft.connector.db.PlayerRepository;

public class PlayerQuitListener implements Listener {

    private final FableConnectorPlugin plugin;

    public PlayerQuitListener(FableConnectorPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        
        plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> {
            PlayerRepository repo = plugin.getPlayerRepository();
            repo.setOffline(player.getUniqueId());
        });
    }
}
