package com.example.integrated.commands;

import com.example.integrated.IntegratedPlugin;
import com.example.integrated.entities.CustomEntityRegistry;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class SpawnMenuCommand implements CommandExecutor, TabCompleter {
    private final IntegratedPlugin plugin;
    private final List<String> mobTypes = Arrays.asList("ghoul", "skinwalker");
    private final List<String> subCommands = Arrays.asList("spawn", "menu", "list", "reload");

    public SpawnMenuCommand(IntegratedPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command,
                             @NotNull String label, @NotNull String[] args) {

        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cЭта команда только для игроков!");
            return true;
        }

        if (!player.hasPermission("integrated.mobs")) {
            player.sendMessage("§cУ вас нет прав для использования этой команды!");
            return true;
        }

        if (args.length == 0) {
            openSpawnMenu(player);
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "spawn":
                if (args.length < 2) {
                    player.sendMessage("§cИспользование: /spawnmob spawn <тип> [количество]");
                    return true;
                }

                String mobType = args[1].toLowerCase();
                int amount = 1;

                if (args.length >= 3) {
                    try {
                        amount = Integer.parseInt(args[2]);
                        amount = Math.min(amount, 10);
                    } catch (NumberFormatException e) {
                        player.sendMessage("§cНеверное количество!");
                        return true;
                    }
                }

                spawnMob(player, mobType, amount);
                break;

            case "menu":
                openSpawnMenu(player);
                break;

            case "list":
                player.sendMessage("§6=== Доступные мобы ===");
                player.sendMessage("§e- ghoul §7- Вурдалак");
                player.sendMessage("§e- skinwalker §7- Скинвокер");
                break;

            case "reload":
                if (player.hasPermission("integrated.admin")) {
                    plugin.getConfigManager().reloadConfig();
                    player.sendMessage("§aКонфигурация мобов перезагружена!");
                } else {
                    player.sendMessage("§cУ вас нет прав!");
                }
                break;

            default:
                player.sendMessage("§cИспользование: /spawnmob [spawn|menu|list|reload]");
                break;
        }

        return true;
    }

    private void openSpawnMenu(Player player) {
        Inventory menu = org.bukkit.Bukkit.createInventory(null, 27, "§8Меню спавна мобов");

        ItemStack ghoul = new ItemStack(Material.ROTTEN_FLESH);
        ItemMeta ghoulMeta = ghoul.getItemMeta();
        ghoulMeta.setDisplayName("§aВурдалак");
        ghoulMeta.setLore(Arrays.asList(
                "§7Нажмите, чтобы получить яйцо",
                "",
                "§eНажмите для получения"
        ));
        ghoul.setItemMeta(ghoulMeta);
        menu.setItem(11, ghoul);

        ItemStack skinwalker = new ItemStack(Material.BONE);
        ItemMeta skinwalkerMeta = skinwalker.getItemMeta();
        skinwalkerMeta.setDisplayName("§5Скинвокер");
        skinwalkerMeta.setLore(Arrays.asList(
                "§7Нажмите, чтобы получить яйцо",
                "",
                "§eНажмите для получения"
        ));
        skinwalker.setItemMeta(skinwalkerMeta);
        menu.setItem(13, skinwalker);

        player.openInventory(menu);
    }

    private void spawnMob(Player player, String mobType, int amount) {
        int spawned = 0;

        for (int i = 0; i < amount; i++) {
            boolean success = CustomEntityRegistry.spawnCustomMob(mobType, player.getLocation());
            if (success) spawned++;
        }

        player.sendMessage("§aЗаспавнено §e" + spawned + " §aмобов типа §e" + mobType);
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command,
                                                @NotNull String alias, @NotNull String[] args) {

        if (!(sender instanceof Player) || !sender.hasPermission("integrated.mobs")) {
            return new ArrayList<>();
        }

        if (args.length == 1) {
            String partial = args[0].toLowerCase();
            return subCommands.stream()
                    .filter(cmd -> cmd.startsWith(partial))
                    .collect(Collectors.toList());
        }

        if (args.length == 2 && args[0].equalsIgnoreCase("spawn")) {
            String partial = args[1].toLowerCase();
            return mobTypes.stream()
                    .filter(type -> type.startsWith(partial))
                    .collect(Collectors.toList());
        }

        return new ArrayList<>();
    }
}