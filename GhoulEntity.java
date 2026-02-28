package com.example.integrated.entities;

import com.example.integrated.IntegratedPlugin;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityTargetEvent;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.UUID;

/**
 * Упрощенная версия GhoulEntity без наследования от Mob
 */
public class GhoulEntity {

    private static final IntegratedPlugin plugin = IntegratedPlugin.getInstance();

    private final LivingEntity entity;
    private final UUID mobUUID;
    private int mobLevel = 1;
    private Player targetPlayer;

    private int aiTaskId = -1;
    private int regenTaskId = -1;

    public GhoulEntity(LivingEntity entity) {
        this.entity = entity;
        this.mobUUID = UUID.randomUUID();

        // Настройка базовых атрибутов
        entity.setMaxHealth(40.0);
        entity.setHealth(40.0);

        entity.customName(Component.text("§c§lВурдалак"));
        entity.setCustomNameVisible(true);

        entity.setMetadata("custom_mob", new FixedMetadataValue(plugin, "ghoul"));
        entity.setMetadata("mob_uuid", new FixedMetadataValue(plugin, mobUUID.toString()));
        entity.setMetadata("mob_level", new FixedMetadataValue(plugin, mobLevel));

        startAITasks();
    }

    private void startAITasks() {
        aiTaskId = new BukkitRunnable() {
            @Override
            public void run() {
                if (entity == null || entity.isDead() || !entity.isValid()) {
                    cancel();
                    return;
                }
                updateAI();
            }
        }.runTaskTimer(plugin, 0L, 2L).getTaskId();

        regenTaskId = new BukkitRunnable() {
            @Override
            public void run() {
                if (entity == null || entity.isDead() || !entity.isValid()) {
                    cancel();
                    return;
                }
                regenerateHealth();
            }
        }.runTaskTimer(plugin, 100L, 100L).getTaskId();
    }

    private void updateAI() {
        if (targetPlayer == null || targetPlayer.isDead() || !targetPlayer.isOnline()) {
            findNearestPlayer();
            return;
        }

        double distance = entity.getLocation().distance(targetPlayer.getLocation());

        if (distance > 32) {
            targetPlayer = null;
            return;
        }

        if (distance > 2) {
            Vector direction = targetPlayer.getLocation().toVector()
                    .subtract(entity.getLocation().toVector()).normalize();
            entity.setVelocity(direction.multiply(0.3));
            entity.getLocation().setDirection(direction);
        } else {
            attackTarget();
        }
    }

    private void findNearestPlayer() {
        double closestDistance = Double.MAX_VALUE;
        Player closestPlayer = null;

        for (Player player : entity.getWorld().getPlayers()) {
            double distance = entity.getLocation().distance(player.getLocation());
            if (distance < 32 && distance < closestDistance) {
                closestDistance = distance;
                closestPlayer = player;
            }
        }

        if (closestPlayer != null) {
            targetPlayer = closestPlayer;
            EntityTargetEvent event = new EntityTargetEvent(entity, targetPlayer,
                    EntityTargetEvent.TargetReason.CLOSEST_PLAYER);
            plugin.getServer().getPluginManager().callEvent(event);
        }
    }

    private void attackTarget() {
        if (targetPlayer == null) return;

        double damage = 6.0 + (mobLevel - 1) * 1.5;

        targetPlayer.damage(damage, entity);

        if (Math.random() < 0.2) {
            targetPlayer.addPotionEffect(new PotionEffect(
                    PotionEffectType.HUNGER, 200, 0));
        }
    }

    private void regenerateHealth() {
        if (entity.getHealth() < entity.getMaxHealth()) {
            double regenAmount = entity.getMaxHealth() * 0.05;
            entity.setHealth(Math.min(entity.getHealth() + regenAmount, entity.getMaxHealth()));
        }
    }

    public void setMobLevel(int level) {
        this.mobLevel = Math.max(1, Math.min(level, 100));

        double healthMultiplier = 1.0 + (mobLevel - 1) * 0.5;
        entity.setMaxHealth(40.0 * healthMultiplier);
        entity.setHealth(entity.getMaxHealth());

        String levelColor = mobLevel > 3 ? "§5" : (mobLevel > 2 ? "§6" : "§c");
        entity.customName(Component.text(levelColor + "§lВурдалак [Ур. " + mobLevel + "]"));

        entity.setMetadata("mob_level", new FixedMetadataValue(plugin, mobLevel));
    }

    public int getMobLevel() { return mobLevel; }
    public UUID getMobUUID() { return mobUUID; }
    public LivingEntity getEntity() { return entity; }

    public void remove() {
        if (aiTaskId != -1) plugin.getServer().getScheduler().cancelTask(aiTaskId);
        if (regenTaskId != -1) plugin.getServer().getScheduler().cancelTask(regenTaskId);
        if (entity != null && !entity.isDead()) {
            entity.remove();
        }
    }

    public static GhoulEntity spawn(Location location, int level) {
        if (location == null || location.getWorld() == null) return null;

        try {
            // Спавним обычного зомби
            LivingEntity zombie = location.getWorld().spawn(location, org.bukkit.entity.Zombie.class);

            // Оборачиваем в нашего менеджера
            GhoulEntity ghoul = new GhoulEntity(zombie);
            ghoul.setMobLevel(level);

            return ghoul;
        } catch (Exception e) {
            plugin.getLogger().severe("Ошибка при спавне Ghoul: " + e.getMessage());
            return null;
        }
    }

    public static GhoulEntity spawn(Location location) {
        return spawn(location, 1);
    }
}