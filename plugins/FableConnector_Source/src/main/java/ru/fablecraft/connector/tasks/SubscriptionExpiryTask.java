package ru.fablecraft.connector.tasks;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import ru.fablecraft.connector.FableConnectorPlugin;
import ru.fablecraft.connector.db.PlayerRepository;

import java.util.List;
import java.util.UUID;

public class SubscriptionExpiryTask extends BukkitRunnable {

    private final FableConnectorPlugin plugin;

    public SubscriptionExpiryTask(FableConnectorPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void run() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            UUID uuid = player.getUniqueId();
            List<PlayerRepository.PendingAction> actions = plugin.getPlayerRepository().claimPendingActions(uuid);
            
            for (PlayerRepository.PendingAction action : actions) {
                if ("revoke_rank".equals(action.actionType)) {
                    String rank = (String) action.payload.get("rank");
                    plugin.getLuckPermsService().revokeRank(uuid, rank).thenAccept(success -> {
                        if (success) {
                            plugin.getPlayerRepository().markActionStatus(action.id, "done", null);
                        } else {
                            plugin.getPlayerRepository().markActionStatus(action.id, "failed", "LuckPerms revoke failed via Task");
                        }
                    });
                }
            }
        }
    }
}
