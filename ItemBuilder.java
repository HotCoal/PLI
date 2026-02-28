package com.example.integrated.utils;

import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;

public class ItemBuilder {

    private final ItemStack itemStack;
    private final ItemMeta itemMeta;

    public ItemBuilder(Material material) {
        this(material, 1);
    }

    public ItemBuilder(Material material, int amount) {
        this.itemStack = new ItemStack(material, amount);
        this.itemMeta = itemStack.getItemMeta();
    }

    public ItemBuilder(ItemStack itemStack) {
        this.itemStack = itemStack.clone();
        this.itemMeta = itemStack.getItemMeta();
    }

    public static ItemBuilder of(Material material) {
        return new ItemBuilder(material);
    }

    public static ItemBuilder of(Material material, int amount) {
        return new ItemBuilder(material, amount);
    }

    public static ItemBuilder of(ItemStack itemStack) {
        return new ItemBuilder(itemStack);
    }

    public static ItemStack modify(ItemStack itemStack, Consumer<ItemBuilder> consumer) {
        ItemBuilder builder = new ItemBuilder(itemStack);
        consumer.accept(builder);
        return builder.build();
    }

    public ItemBuilder amount(int amount) {
        itemStack.setAmount(amount);
        return this;
    }

    public ItemBuilder name(String name) {
        if (itemMeta != null) {
            itemMeta.setDisplayName(name);
        }
        return this;
    }

    public ItemBuilder lore(List<String> lore) {
        if (itemMeta != null) {
            itemMeta.setLore(lore);
        }
        return this;
    }

    public ItemBuilder lore(String... lore) {
        if (itemMeta != null) {
            itemMeta.setLore(Arrays.asList(lore));
        }
        return this;
    }

    public ItemBuilder loreAppend(String line) {
        if (itemMeta != null) {
            List<String> lore = itemMeta.getLore();
            if (lore == null) {
                lore = new ArrayList<>();
            }
            lore.add(line);
            itemMeta.setLore(lore);
        }
        return this;
    }

    public ItemBuilder enchant(Enchantment enchantment, int level) {
        if (itemMeta != null) {
            itemMeta.addEnchant(enchantment, level, true);
        }
        return this;
    }

    public ItemBuilder enchant(Enchantment enchantment, int level, boolean visible) {
        if (itemMeta != null) {
            itemMeta.addEnchant(enchantment, level, true);
            if (!visible) {
                itemMeta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
            }
        }
        return this;
    }

    public ItemBuilder flag(ItemFlag... flags) {
        if (itemMeta != null) {
            itemMeta.addItemFlags(flags);
        }
        return this;
    }

    public ItemBuilder unbreakable(boolean unbreakable) {
        if (itemMeta != null) {
            itemMeta.setUnbreakable(unbreakable);
        }
        return this;
    }

    public ItemBuilder skullOwner(String owner) {
        if (itemMeta instanceof SkullMeta) {
            ((SkullMeta) itemMeta).setOwner(owner);
        }
        return this;
    }

    public ItemBuilder color(Color color) {
        if (itemMeta instanceof LeatherArmorMeta) {
            ((LeatherArmorMeta) itemMeta).setColor(color);
        }
        return this;
    }

    public ItemBuilder customModelData(int data) {
        if (itemMeta != null) {
            itemMeta.setCustomModelData(data);
        }
        return this;
    }

    public ItemBuilder meta(Consumer<ItemMeta> metaConsumer) {
        if (itemMeta != null) {
            metaConsumer.accept(itemMeta);
        }
        return this;
    }

    public ItemStack build() {
        if (itemMeta != null) {
            itemStack.setItemMeta(itemMeta);
        }
        return itemStack.clone();
    }

    public ItemMeta getMeta() {
        return itemMeta;
    }

    public boolean hasMeta() {
        return itemMeta != null;
    }

    public ItemBuilder clone() {
        return new ItemBuilder(itemStack);
    }

    // ========== СТАТИЧЕСКИЕ МЕТОДЫ ДЛЯ ЧАСТО ИСПОЛЬЗУЕМЫХ ПРЕДМЕТОВ ==========

    public static ItemStack createBorder(Material material) {
        return of(material).name("§8").build();
    }

    public static ItemStack createBackButton() {
        return of(Material.ARROW)
                .name("§c§l← Назад")
                .lore("§7Вернуться к предыдущему меню")
                .build();
    }

    public static ItemStack createCloseButton() {
        return of(Material.BARRIER)
                .name("§c§l✗ Закрыть")
                .build();
    }

    public static ItemStack createNextPageItem() {
        return of(Material.ARROW)
                .name("§aСледующая страница →")
                .build();
    }

    public static ItemStack createPreviousPageItem() {
        return of(Material.ARROW)
                .name("§e← Предыдущая страница")
                .build();
    }

    public static ItemStack createInfoItem(String title, String... info) {
        return of(Material.BOOK)
                .name("§6§l" + title)
                .lore(info)
                .build();
    }

    public static ItemStack createProgressItem(String title, int current, int max, String color) {
        double progress = (double) current / max;
        int bars = 20;
        int filled = (int) Math.round(progress * bars);

        StringBuilder bar = new StringBuilder("§8[");
        for (int i = 0; i < bars; i++) {
            bar.append(i < filled ? color + "●" : "§7○");
        }
        bar.append("§8]");

        return of(Material.EXPERIENCE_BOTTLE)
                .name("§6§l" + title)
                .lore(
                        "§7Прогресс: §e" + current + " §7/ §e" + max,
                        bar.toString(),
                        "§8" + Math.round(progress * 100) + "%"
                )
                .build();
    }

    public static ItemStack createRewardItem(String name, String reward, int level,
                                             boolean unlocked, boolean claimed) {
        Material material;
        String status;

        if (claimed) {
            material = Material.LIME_STAINED_GLASS_PANE;
            status = "§b✔ ПОЛУЧЕНО";
        } else if (unlocked) {
            material = Material.CHEST;
            status = "§a⚡ ДОСТУПНО";
        } else {
            material = Material.GRAY_STAINED_GLASS_PANE;
            status = "§c✗ НЕДОСТУПНО";
        }

        return of(material)
                .name("§6§l" + name)
                .lore(
                        "§7Награда: " + reward,
                        "",
                        status
                )
                .amount(level)
                .build();
    }

    public static ItemStack createSkillItem(Material icon, String name, String color,
                                            int level, int xp, int nextXp) {
        double progress = (double) xp / nextXp;
        if (level >= 100) progress = 1.0;

        return of(icon)
                .name(color + "§l" + name)
                .lore(
                        "§7Уровень: " + color + level + " §7/ 100",
                        "§7Опыт: §e" + xp + " §7/ §e" + nextXp,
                        "§7Прогресс: " + createProgressBar(progress, color),
                        "",
                        "§e⚡ Нажмите, чтобы открыть"
                )
                .amount(Math.min(level, 64))
                .build();
    }

    private static String createProgressBar(double progress, String color) {
        int bars = 20;
        int filled = (int) Math.round(progress * bars);

        StringBuilder bar = new StringBuilder("§8[");
        for (int i = 0; i < bars; i++) {
            bar.append(i < filled ? color + "●" : "§7○");
        }
        bar.append("§8]");
        return bar.toString();
    }
}