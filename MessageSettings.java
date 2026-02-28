package com.example.integrated.config;

public class MessageSettings {

    private String prefix = "§8[§6Интегрировано§8] §7";
    private String noPermission = "§c❌ У вас нет прав!";
    private String onlyPlayers = "§c❌ Эта команда только для игроков!";

    public String getPrefix() { return prefix; }
    public void setPrefix(String prefix) { this.prefix = prefix; }

    public String getNoPermission() { return noPermission; }
    public void setNoPermission(String noPermission) { this.noPermission = noPermission; }

    public String getOnlyPlayers() { return onlyPlayers; }
    public void setOnlyPlayers(String onlyPlayers) { this.onlyPlayers = onlyPlayers; }
}