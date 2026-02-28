package com.example.integrated.config;

import org.bukkit.Material;
import java.util.ArrayList;
import java.util.List;

public class SkillSettings {

    private String id;
    private String name;
    private String color = "§7";
    private boolean enabled;
    private Material icon;
    private int slot;
    private List<String> description = new ArrayList<>();

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }

    public Material getIcon() { return icon; }
    public void setIcon(Material icon) { this.icon = icon; }

    public int getSlot() { return slot; }
    public void setSlot(int slot) { this.slot = slot; }

    public List<String> getDescription() { return description; }
    public void setDescription(List<String> description) {
        this.description = description != null ? description : new ArrayList<>();
    }
}