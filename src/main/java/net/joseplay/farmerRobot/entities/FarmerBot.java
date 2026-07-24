package net.joseplay.farmerRobot.entities;

import org.bukkit.Location;

import java.util.UUID;

public interface FarmerBot {
    UUID uuid();

    UUID ownerUUID();

    Location location();

    void tick();
    void anim();
    void stop();
    void spawn();
}
