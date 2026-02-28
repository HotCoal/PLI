package com.example.integrated.entities;

import com.example.integrated.IntegratedPlugin;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.Particle;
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
 * Упрощенная версия Skinwalker без наследования от Mob
 */
public class Skinwalker {

    private static final IntegratedPlugin plugin = IntegratedPlugin.getInstance();

    private final LivingEntity entity;
    private final UUID mobUUID;
    private int mobLevel = 1;
    private Player targetPlayer;

    private int phase = 0; // 0 - обычная, 1 - невидимость, 2 - ярость
    private int phaseTimer = 0;
    private String originalName;

    private int aiTaskId = -1;
    private int abilityTaskId = -1;
    private int phaseTaskId = -1;

    public Skinwalker(LivingEntity entity) {
        this.entity = entity;
        this.mobUUID = UUID.randomUUID();
        this.originalName = "§5§lСкинвокер";

        // Настройка базовых атрибутов
        entity.setMaxHealth(100.0);
        entity.setHealth(100.0);

        entity.customName(Component.text(originalName));
        entity.setCustomNameVisible(true);

        entity.setMetadata("custom_mob", new FixedMetadataValue(plugin, "skinwalker"));
        entity.setMetadata("mob_uuid", new FixedMetadataValue(plugin, mobUUID.toString()));
        entity.setMetadata("mob_level", new FixedMetadataValue(plugin, mobLevel));

        startTasks();
    }

    private void startTasks() {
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

        abilityTaskId = new BukkitRunnable() {
            @Override
            public void run() {
                if (entity == null || entity.isDead() || !entity.isValid()) {
                    cancel();
                    return;
                }
                useSpecialAbility();
            }
        }.runTaskTimer(plugin, 160L, 160L).getTaskId();

        phaseTaskId = new BukkitRunnable() {
            @Override
            public void run() {
                if (entity == null || entity.isDead() || !entity.isValid()) {
                    cancel();
                    return;
                }
                handlePhases();
            }
        }.runTaskTimer(plugin, 20L, 20L).getTaskId();
    }

    private void updateAI() {
        if (targetPlayer == null || targetPlayer.isDead() || !targetPlayer.isOnline()) {
            findNearestPlayer();
            return;
        }

        double distance = entity.getLocation().distance(targetPlayer.getLocation());

        if (distance > 48) {
            targetPlayer = null;
            return;
        }

        if (distance > 3) {
            Vector direction = targetPlayer.getLocation().toVector()
                    .subtract(entity.getLocation().toVector()).normalize();
            entity.setVelocity(direction.multiply(0.3));
            entity.getLocation().setDirection(direction);
        } else {
            attackTarget();
        }

        long currentTime = System.currentTimeMillis();
        // Телепортация раз в 10 секунд
        if (Math.random() < 0.01) { // 1% шанс каждый тик
            performBackstabTeleport();
        }
    }

    private void findNearestPlayer() {
        double closestDistance = Double.MAX_VALUE;
        Player closestPlayer = null;

        for (Player player : entity.getWorld().getPlayers()) {
            double distance = entity.getLocation().distance(player.getLocation());
            if (distance < 48 && distance < closestDistance) {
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

        double damage = 12.0 + (mobLevel - 1) * 3.0;
        if (phase == 2) damage *= 1.5;

        targetPlayer.damage(damage, entity);

        if (phase == 2) {
            targetPlayer.addPotionEffect(new PotionEffect(
                    PotionEffectType.WEAKNESS, 100, 0));
        }
    }

    private void useSpecialAbility() {
        if (targetPlayer == null) return;

        double random = Math.random();

        if (random < 0.4) {
            takePlayerSkin();
        } else {
            blindTarget();
        }
    }

    private void takePlayerSkin() {
        if (targetPlayer == null) return;

        String oldName = entity.customName() != null ? entity.customName().toString() : originalName;
        entity.customName(Component.text("§c" + targetPlayer.getName()));

        entity.getWorld().playSound(entity.getLocation(),
                org.bukkit.Sound.ENTITY_ZOMBIE_VILLAGER_CONVERTED, 1.0f, 0.5f);

        // Возврат имени через 10 секунд
        new BukkitRunnable() {
            @Override
            public void run() {
                if (entity != null && !entity.isDead()) {
                    entity.customName(Component.text(originalName + " [Ур. " + mobLevel + "]"));
                }
            }
        }.runTaskLater(plugin, 200L);
    }

    private void blindTarget() {
        if (targetPlayer == null) return;

        targetPlayer.addPotionEffect(new PotionEffect(
                PotionEffectType.BLINDNESS, 100, 1));
        targetPlayer.addPotionEffect(new PotionEffect(
                PotionEffectType.SLOWNESS, 100, 0));

        targetPlayer.sendMessage("§c❄ Скинвокер ослепил вас!");

        entity.getWorld().playSound(entity.getLocation(),
                org.bukkit.Sound.ENTITY_ILLUSIONER_MIRROR_MOVE, 1.0f, 0.5f);
    }

    private void performBackstabTeleport() {
        if (targetPlayer == null) return;

        Vector direction = targetPlayer.getLocation().getDirection().normalize();
        Location behindLoc = targetPlayer.getLocation().clone()
                .subtract(direction.multiply(3));

        if (isLocationSafe(behindLoc)) {
            entity.teleport(behindLoc);

            entity.getWorld().playSound(entity.getLocation(),
                    org.bukkit.Sound.ENTITY_ENDERMAN_TELEPORT, 1.0f, 0.5f);

            targetPlayer.sendMessage("§c⚠ Скинвокер телепортировался за спину!");
        }
    }

    private boolean isLocationSafe(Location loc) {
        if (loc.getBlock().getType().isSolid()) return false;
        if (loc.clone().add(0, 1, 0).getBlock().getType().isSolid()) return false;
        return !loc.clone().add(0, -1, 0).getBlock().isEmpty();
    }

    private void handlePhases() {
        double healthPercent = entity.getHealth() / entity.getMaxHealth();

        if (healthPercent <= 0.3 && phase < 2) {
            enterRagePhase();
        } else if (healthPercent <= 0.6 && phase < 1) {
            enterInvisibilityPhase();
        }

        if (phase > 0) {
            phaseTimer++;
            if (phaseTimer > 200) { // 10 секунд
                exitCurrentPhase();
            }
        }
    }

    private void enterInvisibilityPhase() {
        phase = 1;
        phaseTimer = 0;

        // Добавляем эффект невидимости
        entity.addPotionEffect(new PotionEffect(
                PotionEffectType.INVISIBILITY, 200, 0));

        entity.getWorld().playSound(entity.getLocation(),
                org.bukkit.Sound.ENTITY_ILLUSIONER_CAST_SPELL, 1.0f, 0.5f);
    }

    private void enterRagePhase() {
        phase = 2;
        phaseTimer = 0;

        entity.getWorld().playSound(entity.getLocation(),
                org.bukkit.Sound.ENTITY_WITHER_SPAWN, 1.0f, 0.7f);

        // ИСПРАВЛЕНО: VILLAGER_ANGRY -> ANGRY_VILLAGER в новых версиях
        entity.getWorld().spawnParticle(Particle.ANGRY_VILLAGER,
                entity.getLocation().add(0, 1, 0), 30, 0.5, 0.5, 0.5, 0);
    }

    private void exitCurrentPhase() {
        if (phase == 1) {
            entity.removePotionEffect(PotionEffectType.INVISIBILITY);
        }
        phase = 0;
        phaseTimer = 0;
    }

    public void setMobLevel(int level) {
        this.mobLevel = Math.max(1, Math.min(level, 100));

        double healthMultiplier = 1.0 + (mobLevel - 1) * 0.6;
        entity.setMaxHealth(100.0 * healthMultiplier);
        entity.setHealth(entity.getMaxHealth());

        String levelColor = mobLevel >= 5 ? "§4" : (mobLevel >= 4 ? "§5" : "§5");
        this.originalName = levelColor + "§lСкинвокер";
        entity.customName(Component.text(originalName + " [Ур. " + mobLevel + "]"));

        entity.setMetadata("mob_level", new FixedMetadataValue(plugin, mobLevel));

        // ИСПРАВЛЕНО: правильные названия эффектов для новых версий
        if (mobLevel >= 3) {
            entity.addPotionEffect(new PotionEffect(
                    PotionEffectType.FIRE_RESISTANCE, PotionEffect.INFINITE_DURATION, 0));
        }
        if (mobLevel >= 4) {
            // ИСПРАВЛЕНО: DAMAGE_RESISTANCE -> RESISTANCE
            entity.addPotionEffect(new PotionEffect(
                    PotionEffectType.RESISTANCE, PotionEffect.INFINITE_DURATION, 0));
        }
        if (mobLevel >= 5) {
            // ИСПРАВЛЕНО: INCREASE_DAMAGE -> STRENGTH
            entity.addPotionEffect(new PotionEffect(
                    PotionEffectType.STRENGTH, PotionEffect.INFINITE_DURATION, 0));
        }
    }

    public int getMobLevel() { return mobLevel; }
    public UUID getMobUUID() { return mobUUID; }
    public int getPhase() { return phase; }
    public LivingEntity getEntity() { return entity; }

    public void remove() {
        if (aiTaskId != -1) plugin.getServer().getScheduler().cancelTask(aiTaskId);
        if (abilityTaskId != -1) plugin.getServer().getScheduler().cancelTask(abilityTaskId);
        if (phaseTaskId != -1) plugin.getServer().getScheduler().cancelTask(phaseTaskId);
        if (entity != null && !entity.isDead()) {
            entity.remove();
        }
    }

    public static Skinwalker spawn(Location location, int level) {
        if (location == null || location.getWorld() == null) return null;

        try {
            // Спавним обычного скелета
            LivingEntity skeleton = location.getWorld().spawn(location, org.bukkit.entity.Skeleton.class);

            // Оборачиваем в нашего менеджера
            Skinwalker skinwalker = new Skinwalker(skeleton);
            skinwalker.setMobLevel(level);

            return skinwalker;
        } catch (Exception e) {
            plugin.getLogger().severe("Ошибка при спавне Skinwalker: " + e.getMessage());
            return null;
        }
    }

    public static Skinwalker spawn(Location location) {
        return spawn(location, 1);
    }
}