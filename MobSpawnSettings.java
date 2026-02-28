package com.example.integrated.config;

import org.bukkit.Material;
import java.util.ArrayList;
import java.util.List;

public class MobSpawnSettings {

    private String id;
    private String name;
    private boolean enabled;
    private double health;
    private double damage;
    private double speed;
    private int skillXp;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }

    public double getHealth() { return health; }
    public void setHealth(double health) { this.health = health; }

    public double getDamage() { return damage; }
    public void setDamage(double damage) { this.damage = damage; }

    public double getSpeed() { return speed; }
    public void setSpeed(double speed) { this.speed = speed; }

    public int getSkillXp() { return skillXp; }
    public void setSkillXp(int skillXp) { this.skillXp = skillXp; }
}