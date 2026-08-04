package ru.fablecraft.connector.tasks;

import org.bukkit.Bukkit;
import org.bukkit.Statistic;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import ru.fablecraft.connector.FableConnectorPlugin;

import java.util.UUID;

public class StatsSyncTask extends BukkitRunnable {

    private final FableConnectorPlugin plugin;

    public StatsSyncTask(FableConnectorPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void run() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            UUID uuid = player.getUniqueId();
            
            long playtimeSeconds = player.getStatistic(Statistic.PLAY_ONE_MINUTE) / 20;
            int kills = player.getStatistic(Statistic.PLAYER_KILLS);
            int deaths = player.getStatistic(Statistic.DEATHS);
            
            // For blocks placed/broken, usually you iterate over materials or just use an aggregate if available.
            // Simplified placeholder
            int blocksPlaced = 0; 
            int blocksBroken = 0;
            
            // For balance, usually we use Vault API. Assuming Vault is set up, or returning 0.0 for now.
            double balance = 0.0; 

            plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> {
                plugin.getStatsRepository().upsertStats(uuid, playtimeSeconds, balance, kills, deaths, blocksPlaced, blocksBroken);
            });
        }
    }
}
