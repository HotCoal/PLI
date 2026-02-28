package com.example.integrated.listeners;

import com.example.integrated.IntegratedPlugin;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.event.player.PlayerJoinEvent;

import java.util.HashSet;
import java.util.Set;

public class SkillListener implements Listener {

    private final IntegratedPlugin plugin;
    private final Set<Material> ORES = new HashSet<>();
    private final Set<Material> LOGS = new HashSet<>();

    public SkillListener(IntegratedPlugin plugin) {
        this.plugin = plugin;

        ORES.add(Material.COAL_ORE);
        ORES.add(Material.IRON_ORE);
        ORES.add(Material.GOLD_ORE);
        ORES.add(Material.DIAMOND_ORE);
        ORES.add(Material.EMERALD_ORE);
        ORES.add(Material.LAPIS_ORE);
        ORES.add(Material.REDSTONE_ORE);

        LOGS.add(Material.OAK_LOG);
        LOGS.add(Material.SPRUCE_LOG);
        LOGS.add(Material.BIRCH_LOG);
        LOGS.add(Material.JUNGLE_LOG);
        LOGS.add(Material.ACACIA_LOG);
        LOGS.add(Material.DARK_OAK_LOG);
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        plugin.getSkillManager().getPlayerSkills(player);
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        if (event.isCancelled()) return;

        Player player = event.getPlayer();
        Material blockType = event.getBlock().getType();

        if (ORES.contains(blockType)) {
            plugin.getSkillManager().addMiningXP(player, 10);
        } else if (LOGS.contains(blockType)) {
            plugin.getSkillManager().addWoodcuttingXP(player, 10);
        }
    }

    @EventHandler
    public void onEntityDeath(EntityDeathEvent event) {
        if (event.getEntity().getKiller() == null) return;

        Player player = event.getEntity().getKiller();

        int xp = switch (event.getEntityType()) {
            case ZOMBIE, SKELETON, SPIDER -> 5;
            case CREEPER -> 8;
            case ENDERMAN -> 15;
            case BLAZE -> 20;
            case WITHER_SKELETON -> 25;
            default -> 2;
        };

        plugin.getSkillManager().addCombatXP(player, xp);
    }

    @EventHandler
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (event.isCancelled()) return;

        if (event.getDamager() instanceof Player &&
                ((Player) event.getDamager()).isBlocking()) {
            Player player = (Player) event.getDamager();
            plugin.getSkillManager().addCombatXP(player, 1);
        }
    }

    @EventHandler
    public void onEntityDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player)) return;

        Player player = (Player) event.getEntity();

        if (event.getFinalDamage() > 0) {
            plugin.getSkillManager().addCombatXP(player, (int) event.getFinalDamage());
        }
    }

    @EventHandler
    public void onPlayerFish(PlayerFishEvent event) {
        if (event.isCancelled()) return;

        Player player = event.getPlayer();

        if (event.getState() == PlayerFishEvent.State.CAUGHT_FISH) {
            plugin.getSkillManager().addFishingXP(player, 5);
        }
    }
}