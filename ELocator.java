package com.example.integrated.entities;

import com.example.integrated.IntegratedPlugin;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

import java.util.Random;

public class ELocator {

    private static final int MAX_ATTEMPTS = 50;
    private static final int MIN_PLAYER_DISTANCE = 8;
    private static final int MAX_PLAYER_DISTANCE = 32;

    public static class LocatorResult {
        private final Location location;
        private final double score;
        private final String reason;

        public LocatorResult(Location location, double score, String reason) {
            this.location = location;
            this.score = score;
            this.reason = reason;
        }

        public Location getLocation() { return location; }
        public double getScore() { return score; }
        public String getReason() { return reason; }
        public boolean isSuccessful() { return location != null && score > 0; }
    }

    public static LocatorResult findSpawnLocation(Player player, String mobType) {
        if (player == null) return new LocatorResult(null, 0, "Игрок не найден");

        Location center = player.getLocation();
        World world = center.getWorld();
        Random random = new Random();

        for (int attempt = 0; attempt < MAX_ATTEMPTS; attempt++) {
            double angle = random.nextDouble() * 2 * Math.PI;
            double distance = MIN_PLAYER_DISTANCE + random.nextDouble() * (MAX_PLAYER_DISTANCE - MIN_PLAYER_DISTANCE);

            int x = center.getBlockX() + (int)(Math.cos(angle) * distance);
            int z = center.getBlockZ() + (int)(Math.sin(angle) * distance);
            int y = findGroundY(world, x, z, 0, 256);

            if (y != -1) {
                Location loc = new Location(world, x + 0.5, y, z + 0.5);
                return new LocatorResult(loc, 1.0, "Найдено место");
            }
        }

        return new LocatorResult(null, 0, "Не найдено подходящее место");
    }

    private static int findGroundY(World world, int x, int z, int minY, int maxY) {
        for (int y = maxY; y >= minY; y--) {
            if (world.getBlockAt(x, y, z).getType().isSolid()) {
                if (world.getBlockAt(x, y + 1, z).isPassable() &&
                        world.getBlockAt(x, y + 2, z).isPassable()) {
                    return y + 1;
                }
            }
        }
        return -1;
    }

    public static boolean isSafeLocation(Location loc) {
        if (loc == null || loc.getWorld() == null) return false;

        World world = loc.getWorld();
        int x = loc.getBlockX();
        int y = loc.getBlockY();
        int z = loc.getBlockZ();

        if (!world.getBlockAt(x, y - 1, z).getType().isSolid()) return false;
        if (!world.getBlockAt(x, y, z).isPassable()) return false;
        if (!world.getBlockAt(x, y + 1, z).isPassable()) return false;

        return true;
    }

    public static Location getRandomLocation(Location center, int radius) {
        World world = center.getWorld();
        Random random = new Random();

        double angle = random.nextDouble() * 2 * Math.PI;
        double distance = random.nextDouble() * radius;

        int x = center.getBlockX() + (int)(Math.cos(angle) * distance);
        int z = center.getBlockZ() + (int)(Math.sin(angle) * distance);
        int y = findGroundY(world, x, z, 0, 256);

        if (y != -1) {
            return new Location(world, x + 0.5, y, z + 0.5);
        }
        return center.clone();
    }

    public static Vector getDirection(Location from, Location to) {
        return to.toVector().subtract(from.toVector()).normalize();
    }
}