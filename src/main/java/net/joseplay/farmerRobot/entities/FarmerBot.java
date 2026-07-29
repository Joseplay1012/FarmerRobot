package net.joseplay.farmerRobot.entities;

import org.bukkit.Location;

import java.util.UUID;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public interface FarmerBot {
    UUID uuid();

    UUID ownerUUID();

    Location location();

    void tick();
    void anim();
    void stop();
    void spawn();
    void tickLogic();

    int getCooldown();
    void setCooldown(int ticks);
    void decrementCooldown();

    default int getInterval() {
        return 5;
    }
}