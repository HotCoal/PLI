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

public class MenuCommand implements CommandExecutor, TabCompleter {
    private final IntegratedPlugin plugin;
    private final List<String> subCommands = Arrays.asList("skills", "collections", "reload");

    public MenuCommand(IntegratedPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command,
                             @NotNull String label, @NotNull String[] args) {

        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cЭта команда только для игроков!");
            return true;
        }

        if (!player.hasPermission("integrated.use")) {
            player.sendMessage("§cУ вас нет прав для использования этой команды!");
            return true;
        }

        // Если команда вызвана как /skills (без аргументов) или /menu skills
        if (args.length == 0) {
            // Проверяем, какой alias был использован
            if (label.equalsIgnoreCase("skills") || label.equalsIgnoreCase("skillsmenu")) {
                // Если команда вызвана как /skills, открываем меню навыков
                player.sendMessage("§aОткрываю меню навыков...");
                plugin.getMenuManager().openSkillsMenu(player);
                return true;
            } else {
                // Если команда вызвана как /menu, открываем главное меню
                plugin.getMenuManager().openMainMenu(player);
                return true;
            }
        }

        // Обработка аргументов
        switch (args[0].toLowerCase()) {
            case "skills":
                player.sendMessage("§aОткрываю меню навыков...");
                plugin.getMenuManager().openSkillsMenu(player);
                break;
            case "collections":
                plugin.getMenuManager().openCollectionMainMenu(player);
                break;
            case "reload":
                if (player.hasPermission("integrated.admin")) {
                    plugin.reload();
                    player.sendMessage("§aПлагин перезагружен!");
                } else {
                    player.sendMessage("§cУ вас нет прав!");
                }
                break;
            default:
                player.sendMessage("§cИспользование: §e/menu [skills|collections|reload]");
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