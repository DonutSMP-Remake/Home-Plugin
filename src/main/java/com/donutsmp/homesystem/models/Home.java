package com.donutsmp.homesystem.models;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;

import java.sql.Timestamp;
import java.util.UUID;

public class Home {

    private final int id;
    private final UUID playerUuid;
    private final String name;
    private final String worldName;
    private final double x;
    private final double y;
    private final double z;
    private final float yaw;
    private final float pitch;
    private final Timestamp createdAt;

    public Home(int id, UUID playerUuid, String name, String worldName, double x, double y, double z, float yaw, float pitch, Timestamp createdAt) {
        this.id = id;
        this.playerUuid = playerUuid;
        this.name = name;
        this.worldName = worldName;
        this.x = x;
        this.y = y;
        this.z = z;
        this.yaw = yaw;
        this.pitch = pitch;
        this.createdAt = createdAt;
    }

    public int getId() {
        return id;
    }

    public UUID getPlayerUuid() {
        return playerUuid;
    }

    public String getName() {
        return name;
    }

    public String getWorldName() {
        return worldName;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }


    public double getZ() {
        return z;
    }

    public float getYaw() {
        return yaw;
    }

    public float getPitch() {
        return pitch;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public Location getLocation() {
        World world = Bukkit.getWorld(worldName);
        if (world == null) {
            return null;
        }
        return new Location(world, x, y, z, yaw, pitch);
    }

    @Override
    public String toString() {
        return "Home{name='" + name + "', world='" + worldName + "', x=" + x + ", y=" + y + ", z=" + z + "}";
    }
}
