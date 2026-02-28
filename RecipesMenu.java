package com.example.integrated.menus;

import com.example.integrated.IntegratedPlugin;
import com.example.integrated.data.PlayerData;
import com.example.integrated.utils.ItemBuilder;
import org.bukkit.Bukkit;
import org.bukkit.inventory.ItemStack;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

import java.util.*;

public class RecipesMenu {

    private final IntegratedPlugin plugin;
    private final Player player;
    private final PlayerData playerData;

    private static class UnlockableRecipe {
        final String name;
        final Material result;
        final String requirement;
        final List<String> ingredients;

        UnlockableRecipe(String name, Material result, String requirement, List<String> ingredients) {
            this.name = name;
            this.result = result;
            this.requirement = requirement;
            this.ingredients = ingredients;
        }
    }

    private static final Map<String, List<UnlockableRecipe>> COLLECTION_RECIPES = new HashMap<>();

    static {
        // Рецепты для майнинга
        List<UnlockableRecipe> miningRecipes = Arrays.asList(
                new UnlockableRecipe("Железный блок", Material.IRON_BLOCK, "§e100 §7железа",
                        Arrays.asList("9x Железный слиток")),
                new UnlockableRecipe("Золотой блок", Material.GOLD_BLOCK, "§e50 §7золота",
                        Arrays.asList("9x Золотой слиток")),
                new UnlockableRecipe("Алмазный блок", Material.DIAMOND_BLOCK, "§e25 §7алмазов",
                        Arrays.asList("9x Алмаз"))
        );
        COLLECTION_RECIPES.put("mining", miningRecipes);

        // Рецепты для рыбалки
        List<UnlockableRecipe> fishingRecipes = Arrays.asList(
                new UnlockableRecipe("Жареная треска", Material.COOKED_COD, "§e50 §7трески",
                        Arrays.asList("1x Треска", "1x Уголь")),
                new UnlockableRecipe("Морской фонарь", Material.SEA_LANTERN, "§e20 §7призмарина",
                        Arrays.asList("4x Призмариновый осколок", "4x Кристалл призмарина"))
        );
        COLLECTION_RECIPES.put("fishing", fishingRecipes);
    }

    public RecipesMenu(IntegratedPlugin plugin, Player player) {
        this.plugin = plugin;
        this.player = player;
        this.playerData = plugin.getDatabaseManager().getPlayerData(player);
    }

    public void open() {
        Inventory menu = Bukkit.createInventory(null, 54, "§d§l📚 Рецепты");

        fillBorder(menu);
        menu.setItem(10, createCategoryItem("mining", Material.DIAMOND_PICKAXE, "§7Майнинг"));
        menu.setItem(12, createCategoryItem("fishing", Material.FISHING_ROD, "§bРыбалка"));
        menu.setItem(14, createCategoryItem("farming", Material.IRON_HOE, "§aФермерство"));
        menu.setItem(16, createCategoryItem("woodcutting", Material.IRON_AXE, "§6Рубка"));
        menu.setItem(28, createCategoryItem("hunting", Material.BOW, "§cОхота"));
        menu.setItem(40, createInfoItem());
        menu.setItem(49, createBackButton());

        player.openInventory(menu);
    }

    public void openCollectionRecipes(String collectionType, String collectionName) {
        Inventory menu = Bukkit.createInventory(null, 54, "§d§l📚 " + collectionName);

        fillBorder(menu);
        menu.setItem(4, createCollectionInfoItem(collectionType));
        placeRecipes(menu, COLLECTION_RECIPES.get(collectionType));
        menu.setItem(49, createBackToCategoriesItem());

        player.openInventory(menu);
    }

    private void fillBorder(Inventory menu) {
        ItemStack border = ItemBuilder.of(Material.PURPLE_STAINED_GLASS_PANE)
                .name("§8").build();

        for (int i = 0; i < 9; i++) {
            menu.setItem(i, border);
            menu.setItem(45 + i, border);
        }
        for (int i = 1; i <= 4; i++) {
            menu.setItem(i * 9, border);
            menu.setItem(i * 9 + 8, border);
        }
    }

    private ItemStack createCategoryItem(String type, Material icon, String name) {
        List<UnlockableRecipe> recipes = COLLECTION_RECIPES.get(type);
        int total = recipes != null ? recipes.size() : 0;

        return ItemBuilder.of(icon)
                .name(name + "§l рецепты")
                .lore(
                        "§7Рецепты, разблокируемые",
                        "§7коллекцией " + name,
                        "",
                        "§7Доступно: §e0 §7/ " + total,
                        "",
                        "§e⚡ Нажмите, чтобы открыть"
                )
                .build();
    }

    private ItemStack createCollectionInfoItem(String collectionType) {
        int collectionLevel = playerData.getCollectionLevel(collectionType);
        int totalItems = playerData.getTotalCollectionAmount(collectionType);

        return ItemBuilder.of(getCollectionIcon(collectionType))
                .name("§6§l" + getCollectionName(collectionType))
                .lore(
                        "§7Уровень коллекции: §e" + collectionLevel,
                        "§7Собрано предметов: §e" + formatNumber(totalItems)
                )
                .build();
    }

    private ItemStack createInfoItem() {
        return ItemBuilder.of(Material.KNOWLEDGE_BOOK)
                .name("§d§lО рецептах")
                .lore(
                        "§7Здесь собраны особые рецепты,",
                        "§7которые открываются по мере",
                        "§7прогресса в коллекциях!"
                )
                .build();
    }

    private ItemStack createBackButton() {
        return ItemBuilder.of(Material.ARROW)
                .name("§c§l← Назад")
                .lore("§7Вернуться в главное меню")
                .build();
    }

    private ItemStack createBackToCategoriesItem() {
        return ItemBuilder.of(Material.ARROW)
                .name("§c§l← К категориям")
                .lore("§7Вернуться к списку категорий")
                .build();
    }

    private void placeRecipes(Inventory menu, List<UnlockableRecipe> recipes) {
        if (recipes == null) return;

        int[] slots = {19, 20, 21, 22, 23, 24, 25, 28, 29, 30, 31, 32, 33, 34};

        for (int i = 0; i < Math.min(recipes.size(), slots.length); i++) {
            UnlockableRecipe recipe = recipes.get(i);
            menu.setItem(slots[i], createRecipeItem(recipe));
        }
    }

    private ItemStack createRecipeItem(UnlockableRecipe recipe) {
        List<String> lore = new ArrayList<>();
        lore.add("§7Требуется: " + recipe.requirement);
        lore.add("");
        lore.add("§6Ингредиенты:");
        for (String ingredient : recipe.ingredients) {
            lore.add("§7  " + ingredient);
        }
        lore.add("");
        lore.add("§7Результат: §f" + recipe.name);

        return ItemBuilder.of(recipe.result)
                .name("§6§l" + recipe.name)
                .lore(lore)
                .build();
    }

    private Material getCollectionIcon(String type) {
        switch (type) {
            case "mining": return Material.DIAMOND_PICKAXE;
            case "fishing": return Material.FISHING_ROD;
            case "farming": return Material.IRON_HOE;
            case "woodcutting": return Material.IRON_AXE;
            case "hunting": return Material.BOW;
            default: return Material.BOOK;
        }
    }

    private String getCollectionName(String type) {
        switch (type) {
            case "mining": return "⛏ Майнинг";
            case "fishing": return "🎣 Рыбалка";
            case "farming": return "🌾 Фермерство";
            case "woodcutting": return "🪓 Рубка";
            case "hunting": return "🏹 Охота";
            default: return type;
        }
    }

    private String formatNumber(int number) {
        if (number >= 1000000) return String.format("%.1fM", number / 1000000.0);
        if (number >= 1000) return String.format("%.1fK", number / 1000.0);
        return String.valueOf(number);
    }

    public void handleMainClick(int slot) {
        switch (slot) {
            case 10:
                openCollectionRecipes("mining", "§7Майнинг");
                break;
            case 12:
                openCollectionRecipes("fishing", "§bРыбалка");
                break;
            case 49:
                plugin.getMenuManager().openMainMenu(player);
                break;
        }
    }

    public void handleCollectionClick(int slot) {
        if (slot == 49) {
            open();
        }
    }
}