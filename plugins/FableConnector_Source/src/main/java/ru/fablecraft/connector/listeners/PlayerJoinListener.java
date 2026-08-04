package ru.fablecraft.connector.listeners;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

import ru.fablecraft.connector.FableConnectorPlugin;
import ru.fablecraft.connector.db.PlayerRepository;

import java.util.List;
import java.util.Base64;

import com.destroystokyo.paper.profile.PlayerProfile;
import com.destroystokyo.paper.profile.ProfileProperty;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public class PlayerJoinListener implements Listener {

    private final FableConnectorPlugin plugin;

    public PlayerJoinListener(FableConnectorPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        
        // Delay slightly to ensure client brand is received
        plugin.getServer().getScheduler().runTaskLaterAsynchronously(plugin, () -> {
            if (!player.isOnline()) return;

            String launcher = player.getClientBrandName();
            if (launcher == null || launcher.isEmpty()) {
                launcher = "unknown";
            }

            String skinTextureId = null;
            try {
                PlayerProfile profile = player.getPlayerProfile();
                for (ProfileProperty property : profile.getProperties()) {
                    if ("textures".equals(property.getName())) {
                        String value = property.getValue();
                        String decoded = new String(Base64.getDecoder().decode(value));
                        JsonObject json = JsonParser.parseString(decoded).getAsJsonObject();
                        if (json.has("textures") && json.getAsJsonObject("textures").has("SKIN")) {
                            String url = json.getAsJsonObject("textures").getAsJsonObject("SKIN").get("url").getAsString();
                            if (url != null && url.contains("/")) {
                                skinTextureId = url.substring(url.lastIndexOf('/') + 1);
                            }
                        }
                    }
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }

            PlayerRepository repo = plugin.getPlayerRepository();
            repo.upsertPlayer(player.getUniqueId(), player.getName(), skinTextureId, launcher);

            List<PlayerRepository.PendingAction> actions = repo.claimPendingActions(player.getUniqueId());
            for (PlayerRepository.PendingAction action : actions) {
                processAction(player, action);
            }
        }, 40L); // 2 seconds delay
    }

    private void processAction(Player player, PlayerRepository.PendingAction action) {
        try {
            if ("grant_rank".equals(action.actionType)) {
                String rank = (String) action.payload.get("rank");
                plugin.getLuckPermsService().grantRank(player.getUniqueId(), rank).thenAccept(success -> {
                    if (success) {
                        plugin.getPlayerRepository().markActionStatus(action.id, "done", null);
                    } else {
                        plugin.getPlayerRepository().markActionStatus(action.id, "failed", "LuckPerms grant failed");
                    }
                });
            } else if ("revoke_rank".equals(action.actionType)) {
                String rank = (String) action.payload.get("rank");
                plugin.getLuckPermsService().revokeRank(player.getUniqueId(), rank).thenAccept(success -> {
                    if (success) {
                        plugin.getPlayerRepository().markActionStatus(action.id, "done", null);
                    } else {
                        plugin.getPlayerRepository().markActionStatus(action.id, "failed", "LuckPerms revoke failed");
                    }
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
            plugin.getPlayerRepository().markActionStatus(action.id, "failed", e.getMessage());
        }
    }
}
