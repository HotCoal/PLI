package com.example.integrated.listeners;

import com.example.integrated.IntegratedPlugin;
import com.example.integrated.entities.CustomEntityRegistry;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityTargetEvent;

public class EntityListeners implements Listener {

    private final IntegratedPlugin plugin;

    public EntityListeners(IntegratedPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onEntityTarget(EntityTargetEvent event) {
        if (event.isCancelled()) return;

        if (CustomEntityRegistry.isCustomMob(event.getEntity()) &&
                event.getTarget() instanceof Player) {
            // Дополнительная логика при выборе цели
        }
    }

    @EventHandler
    public void onEntityDamage(EntityDamageByEntityEvent event) {
        if (event.isCancelled()) return;

        if (CustomEntityRegistry.isCustomMob(event.getDamager())) {
            int level = CustomEntityRegistry.getCustomMobLevel(event.getDamager());
            event.setDamage(event.getDamage() * (1 + (level - 1) * 0.2));
        }
    }

    @EventHandler
    public void onEntityDeath(EntityDeathEvent event) {
        LivingEntity entity = event.getEntity();

        if (CustomEntityRegistry.isCustomMob(entity)) {
            String type = CustomEntityRegistry.getCustomMobType(entity);
            int level = CustomEntityRegistry.getCustomMobLevel(entity);

            if (entity.getKiller() != null) {
                Player killer = entity.getKiller();

                if (plugin.getSkillManager() != null) {
                    plugin.getSkillManager().addCombatXP(killer, level * 10);
                }

                killer.sendMessage("§5✦ Убит " + type + " " + level + " уровня!");
            }
        }
    }
}