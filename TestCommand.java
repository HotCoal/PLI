package com.example.integrated.commands;

import com.example.integrated.IntegratedPlugin;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class TestCommand implements CommandExecutor {
    private final IntegratedPlugin plugin;

    public TestCommand(IntegratedPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command,
                             @NotNull String label, @NotNull String[] args) {

        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cЭта команда только для игроков!");
            return true;
        }

        if (!player.hasPermission("integrated.admin")) {
            player.sendMessage("§cУ вас нет прав!");
            return true;
        }

        player.sendMessage("§6=== Информация о плагине ===");
        player.sendMessage("§7Версия: §e" + plugin.getDescription().getVersion());
        player.sendMessage("§7Статус:");
        player.sendMessage("§7  Коллекции: " + (plugin.getCollectionManager() != null ? "§a✓" : "§c✗"));
        player.sendMessage("§7  Навыки: " + (plugin.getSkillManager() != null ? "§a✓" : "§c✗"));
        player.sendMessage("§7  Мобы: " + (plugin.getMobSpawnManager() != null ? "§a✓" : "§c✗"));

        return true;
    }
}