package com.example.integrated.commands;

import com.example.integrated.IntegratedPlugin;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class CollectionCommand implements CommandExecutor, TabCompleter {
    private final IntegratedPlugin plugin;
    private final List<String> subCommands = Arrays.asList("mining", "fishing", "farming", "woodcutting", "hunting", "reload");

    public CollectionCommand(IntegratedPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command,
                             @NotNull String label, @NotNull String[] args) {

        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cЭта команда только для игроков!");
            return true;
        }

        if (!player.hasPermission("integrated.collections")) {
            player.sendMessage("§cУ вас нет прав для использования этой команды!");
            return true;
        }

        if (args.length == 0) {
            plugin.getMenuManager().openCollectionMainMenu(player);
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "mining":
                plugin.getMenuManager().openMiningCollection(player);
                break;
            case "fishing":
                plugin.getMenuManager().openFishingCollection(player);
                break;
            case "farming":
                plugin.getMenuManager().openFarmingCollection(player);
                break;
            case "woodcutting":
                plugin.getMenuManager().openWoodcuttingCollection(player);
                break;
            case "hunting":
                plugin.getMenuManager().openHuntingCollection(player);
                break;
            case "reload":
                if (player.hasPermission("integrated.admin")) {
                    plugin.reload();
                    player.sendMessage("§aКонфигурация перезагружена!");
                } else {
                    player.sendMessage("§cУ вас нет прав для перезагрузки!");
                }
                break;
            default:
                player.sendMessage("§cНеизвестная подкоманда!");
                player.sendMessage("§7Использование: §e/collection [mining|fishing|farming|woodcutting|hunting|reload]");
                break;
        }

        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command,
                                                @NotNull String alias, @NotNull String[] args) {

        if (args.length == 1) {
            String partial = args[0].toLowerCase();
            return subCommands.stream()
                    .filter(cmd -> cmd.startsWith(partial))
                    .collect(Collectors.toList());
        }

        return new ArrayList<>();
    }
}