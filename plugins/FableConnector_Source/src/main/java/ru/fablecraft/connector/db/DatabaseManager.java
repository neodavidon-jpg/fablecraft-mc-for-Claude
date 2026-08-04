package ru.fablecraft.connector.db;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.bukkit.configuration.file.FileConfiguration;
import ru.fablecraft.connector.FableConnectorPlugin;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Optional;

public class DatabaseManager {

    private final FableConnectorPlugin plugin;
    private HikariDataSource dataSource;

    public DatabaseManager(FableConnectorPlugin plugin) {
        this.plugin = plugin;
    }

    public void init() {
        FileConfiguration config = plugin.getConfig();
        String url = config.getString("database.jdbc.url");
        String username = config.getString("database.jdbc.username");
        String password = config.getString("database.jdbc.password");
        
        if (password != null && password.startsWith("${") && password.endsWith("}")) {
            String envVarName = password.substring(2, password.length() - 1);
            password = System.getenv(envVarName);
            if (password == null) {
                plugin.getLogger().severe("Environment variable " + envVarName + " is not set! Disabling plugin.");
                plugin.getServer().getPluginManager().disablePlugin(plugin);
                return;
            }
        }

        HikariConfig hikariConfig = new HikariConfig();
        hikariConfig.setJdbcUrl(url);
        hikariConfig.setUsername(username);
        hikariConfig.setPassword(password);
        hikariConfig.setMaximumPoolSize(config.getInt("database.jdbc.pool-size", 5));
        hikariConfig.setConnectionTimeout(config.getLong("database.jdbc.connection-timeout-ms", 3000));
        
        int preparedStatementCacheQueries = config.getInt("database.jdbc.prepared-statement-cache-queries", 0);
        hikariConfig.addDataSourceProperty("preparedStatementCacheQueries", String.valueOf(preparedStatementCacheQueries));

        dataSource = new HikariDataSource(hikariConfig);
        plugin.getLogger().info("Database connected via HikariCP.");
    }

    public void shutdown() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
            plugin.getLogger().info("Database connection closed.");
        }
    }

    public Optional<Connection> getConnection() {
        try {
            if (dataSource != null) {
                return Optional.of(dataSource.getConnection());
            }
        } catch (SQLException e) {
            plugin.getLogger().severe("Failed to get database connection: " + e.getMessage());
        }
        return Optional.empty();
    }
}
