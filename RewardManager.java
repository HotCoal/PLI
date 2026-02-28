package com.example.integrated.managers;

import com.example.integrated.IntegratedPlugin;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class RewardManager {

    private final IntegratedPlugin plugin;
    private final Map<UUID, Set<String>> claimedRewards;
    private final Map<String, List<Reward>> collectionRewards;
    private final Map<String, Map<Integer, List<Reward>>> skillRewards;

    public enum RewardType {
        ITEM, COMMAND, MONEY, EXPERIENCE, SKILL_XP, TITLE, MESSAGE
    }

    public static class Reward {
        private final RewardType type;
        private final String value;
        private final int amount;
        private final double chance;

        public Reward(RewardType type, String value, int amount, double chance) {
            this.type = type;
            this.value = value;
            this.amount = amount;
            this.chance = chance;
        }

        public RewardType getType() { return type; }
        public String getValue() { return value; }
        public int getAmount() { return amount; }
        public double getChance() { return chance; }
    }

    public RewardManager(IntegratedPlugin plugin) {
        this.plugin = plugin;
        this.claimedRewards = new ConcurrentHashMap<>();
        this.collectionRewards = new HashMap<>();
        this.skillRewards = new HashMap<>();

        initializeRewards();
    }

    private void initializeRewards() {
        // Награды для майнинга
        List<Reward> miningRewards = Arrays.asList(
                new Reward(RewardType.ITEM, "STONE", 64, 1.0),
                new Reward(RewardType.ITEM, "IRON_INGOT", 16, 0.5),
                new Reward(RewardType.EXPERIENCE, "xp", 100, 0.8)
        );
        collectionRewards.put("mining", miningRewards);

        // Награды для рыбалки
        List<Reward> fishingRewards = Arrays.asList(
                new Reward(RewardType.ITEM, "COD", 16, 1.0),
                new Reward(RewardType.ITEM, "SALMON", 8, 0.7),
                new Reward(RewardType.EXPERIENCE, "xp", 50, 0.6)
        );
        collectionRewards.put("fishing", fishingRewards);

        // Награды для навыков
        Map<Integer, List<Reward>> combatRewards = new HashMap<>();
        combatRewards.put(5, Arrays.asList(
                new Reward(RewardType.ITEM, "STONE_SWORD", 1, 1.0),
                new Reward(RewardType.EXPERIENCE, "xp", 200, 1.0)
        ));
        combatRewards.put(10, Arrays.asList(
                new Reward(RewardType.ITEM, "IRON_SWORD", 1, 1.0),
                new Reward(RewardType.MONEY, "money", 100, 1.0)
        ));
        skillRewards.put("combat", combatRewards);

        Map<Integer, List<Reward>> miningSkillRewards = new HashMap<>();
        miningSkillRewards.put(5, Arrays.asList(
                new Reward(RewardType.ITEM, "STONE_PICKAXE", 1, 1.0),
                new Reward(RewardType.ITEM, "TORCH", 64, 1.0)
        ));
        skillRewards.put("mining", miningSkillRewards);
    }

    public boolean claimCollectionReward(Player player, String collectionType, Material material) {
        String rewardKey = "collection_" + collectionType + "_" + material.name();

        if (hasClaimedReward(player, rewardKey)) {
            player.sendMessage("§cВы уже получили эту награду!");
            return false;
        }

        List<Reward> rewards = collectionRewards.get(collectionType);
        if (rewards == null || rewards.isEmpty()) return false;

        int given = 0;
        for (Reward reward : rewards) {
            if (Math.random() <= reward.getChance()) {
                if (giveReward(player, reward)) {
                    given++;
                }
            }
        }

        if (given > 0) {
            markRewardAsClaimed(player, rewardKey);
            player.sendMessage("§aПолучено " + given + " наград!");
            playRewardEffect(player);
            return true;
        }

        return false;
    }

    public boolean claimCollectionMilestone(Player player, String collectionType, int milestone) {
        String rewardKey = "collection_milestone_" + collectionType + "_" + milestone;

        if (hasClaimedReward(player, rewardKey)) return false;

        List<Reward> milestoneRewards = getMilestoneRewards(collectionType, milestone);
        for (Reward reward : milestoneRewards) {
            giveReward(player, reward);
        }

        markRewardAsClaimed(player, rewardKey);
        player.sendMessage("§6✦ Награда за " + milestone + " предметов!");
        playRewardEffect(player);
        return true;
    }

    private List<Reward> getMilestoneRewards(String collectionType, int milestone) {
        List<Reward> rewards = new ArrayList<>();

        switch (milestone) {
            case 1000:
                rewards.add(new Reward(RewardType.TITLE, "Коллекционер", 1, 1.0));
                rewards.add(new Reward(RewardType.ITEM, "EXPERIENCE_BOTTLE", 32, 1.0));
                break;
            case 5000:
                rewards.add(new Reward(RewardType.TITLE, "Мастер коллекций", 1, 1.0));
                rewards.add(new Reward(RewardType.ITEM, "DIAMOND", 16, 1.0));
                break;
            case 10000:
                rewards.add(new Reward(RewardType.TITLE, "Легендарный коллекционер", 1, 1.0));
                rewards.add(new Reward(RewardType.ITEM, "NETHERITE_INGOT", 1, 1.0));
                break;
        }

        return rewards;
    }

    public boolean claimSkillReward(Player player, String skillType, int level) {
        String rewardKey = "skill_" + skillType + "_" + level;

        if (hasClaimedReward(player, rewardKey)) {
            player.sendMessage("§cВы уже получили эту награду!");
            return false;
        }

        Map<Integer, List<Reward>> levelRewards = skillRewards.get(skillType);
        if (levelRewards == null) return false;

        List<Reward> rewards = levelRewards.get(level);
        if (rewards == null || rewards.isEmpty()) return false;

        for (Reward reward : rewards) {
            giveReward(player, reward);
        }

        markRewardAsClaimed(player, rewardKey);
        player.sendMessage("§aПолучены награды за " + skillType + " " + level + " уровня!");
        playRewardEffect(player);
        return true;
    }

    public boolean isSkillRewardAvailable(Player player, String skillType, int level) {
        String rewardKey = "skill_" + skillType + "_" + level;
        return !hasClaimedReward(player, rewardKey);
    }

    private boolean giveReward(Player player, Reward reward) {
        try {
            switch (reward.getType()) {
                case ITEM:
                    return giveItemReward(player, reward);
                case COMMAND:
                    return executeCommandReward(player, reward);
                case MONEY:
                    return giveMoneyReward(player, reward);
                case EXPERIENCE:
                    player.giveExp(reward.getAmount());
                    return true;
                case TITLE:
                    player.sendMessage("§6✦ Получен титул: " + reward.getValue());
                    return true;
                case MESSAGE:
                    player.sendMessage(reward.getValue());
                    return true;
                default:
                    return false;
            }
        } catch (Exception e) {
            plugin.getLogger().warning("Ошибка выдачи награды: " + e.getMessage());
            return false;
        }
    }

    private boolean giveItemReward(Player player, Reward reward) {
        try {
            Material material = Material.valueOf(reward.getValue());
            ItemStack item = new ItemStack(material, reward.getAmount());
            player.getInventory().addItem(item);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private boolean executeCommandReward(Player player, Reward reward) {
        String command = reward.getValue()
                .replace("{player}", player.getName());

        return plugin.getServer().dispatchCommand(
                plugin.getServer().getConsoleSender(), command);
    }

    private boolean giveMoneyReward(Player player, Reward reward) {
        if (plugin.getServer().getPluginManager().getPlugin("Vault") == null) {
            return false;
        }
        player.sendMessage("§a+" + reward.getAmount() + " монет!");
        return true;
    }

    private boolean hasClaimedReward(Player player, String rewardKey) {
        Set<String> playerRewards = claimedRewards.get(player.getUniqueId());
        return playerRewards != null && playerRewards.contains(rewardKey);
    }

    private void markRewardAsClaimed(Player player, String rewardKey) {
        claimedRewards.computeIfAbsent(player.getUniqueId(), k -> new HashSet<>())
                .add(rewardKey);
    }

    private void playRewardEffect(Player player) {
        // ИСПРАВЛЕНО: используем правильные названия звуков и частиц для новых версий
        player.playSound(player.getLocation(),
                Sound.ENTITY_PLAYER_LEVELUP, 0.7f, 1.5f);

        // ИСПРАВЛЕНО: VILLAGER_HAPPY -> HAPPY_VILLAGER в новых версиях
        player.spawnParticle(Particle.HAPPY_VILLAGER,
                player.getLocation().add(0, 1, 0), 30, 0.5, 0.5, 0.5);
    }

    public void saveRewards() {
        // В реальном проекте здесь должно быть сохранение в БД
    }

    public void loadRewards() {
        // В реальном проекте здесь должна быть загрузка из БД
    }

    public void clearPlayerData(Player player) {
        claimedRewards.remove(player.getUniqueId());
    }

    public Map<String, Object> getStats() {
        Map<String, Object> stats = new HashMap<>();
        int total = claimedRewards.values().stream().mapToInt(Set::size).sum();
        stats.put("total_claimed", total);
        return stats;
    }

    public void shutdown() {
        saveRewards();
        claimedRewards.clear();
    }
}