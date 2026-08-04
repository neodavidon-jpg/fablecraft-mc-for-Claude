package ru.fablecraft.connector;

import org.bukkit.plugin.java.JavaPlugin;
import ru.fablecraft.connector.commands.LinkCommand;
import ru.fablecraft.connector.db.DatabaseManager;
import ru.fablecraft.connector.db.PlayerRepository;
import ru.fablecraft.connector.db.StatsRepository;
import ru.fablecraft.connector.listeners.PlayerJoinListener;
import ru.fablecraft.connector.listeners.PlayerQuitListener;
import ru.fablecraft.connector.luckperms.LuckPermsService;
import ru.fablecraft.connector.tasks.StatsSyncTask;
import ru.fablecraft.connector.tasks.SubscriptionExpiryTask;

public class FableConnectorPlugin extends JavaPlugin {

    private DatabaseManager databaseManager;
    private PlayerRepository playerRepository;
    private StatsRepository statsRepository;
    private LuckPermsService luckPermsService;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        
        databaseManager = new DatabaseManager(this);
        databaseManager.init();
        
        playerRepository = new PlayerRepository(databaseManager);
        statsRepository = new StatsRepository(databaseManager);
        luckPermsService = new LuckPermsService();
        
        getCommand("link").setExecutor(new LinkCommand(this));
        getServer().getPluginManager().registerEvents(new PlayerJoinListener(this), this);
        getServer().getPluginManager().registerEvents(new PlayerQuitListener(this), this);
        
        long subInterval = getConfig().getLong("tasks.subscription-poll-interval-minutes", 2) * 20L * 60L;
        new SubscriptionExpiryTask(this).runTaskTimerAsynchronously(this, subInterval, subInterval);
        
        long statsInterval = getConfig().getLong("tasks.stats-sync-interval-minutes", 5) * 20L * 60L;
        new StatsSyncTask(this).runTaskTimerAsynchronously(this, statsInterval, statsInterval);
        
        // Update server status every minute
        new ru.fablecraft.connector.tasks.ServerStatusTask(this).runTaskTimerAsynchronously(this, 0L, 20L * 60L);
        
        getLogger().info("FableConnector has been enabled!");
    }

    @Override
    public void onDisable() {
        if (databaseManager != null) {
            // Set server offline before shutting down
            try {
                databaseManager.getConnection().ifPresent(conn -> {
                    try (java.sql.PreparedStatement stmt = conn.prepareStatement("UPDATE public.server_status SET is_online = false, online_players = 0, updated_at = now() WHERE id = 1")) {
                        stmt.executeUpdate();
                    } catch (Exception ignored) {}
                });
            } catch (Exception ignored) {}
            
            databaseManager.shutdown();
        }
        getLogger().info("FableConnector has been disabled.");
    }
    
    public DatabaseManager getDatabaseManager() {
        return databaseManager;
    }
    
    public PlayerRepository getPlayerRepository() {
        return playerRepository;
    }
    
    public StatsRepository getStatsRepository() {
        return statsRepository;
    }
    
    public LuckPermsService getLuckPermsService() {
        return luckPermsService;
    }
}
