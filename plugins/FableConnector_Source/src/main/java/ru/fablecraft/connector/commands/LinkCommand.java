package ru.fablecraft.connector.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import ru.fablecraft.connector.FableConnectorPlugin;

import java.util.Optional;

public class LinkCommand implements CommandExecutor {

    private final FableConnectorPlugin plugin;

    public LinkCommand(FableConnectorPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("This command can only be run by a player.");
            return true;
        }

        plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> {
            Optional<String> codeOpt = plugin.getPlayerRepository().generateLinkCode(player.getUniqueId());
            
            plugin.getServer().getScheduler().runTask(plugin, () -> {
                if (codeOpt.isPresent()) {
                    player.sendMessage("§aYour link code is: §e" + codeOpt.get());
                    player.sendMessage("§aEnter this code on the website. It expires in 10 minutes.");
                } else {
                    player.sendMessage("§cFailed to generate link code. Please contact an admin.");
                }
            });
        });

        return true;
    }
}
