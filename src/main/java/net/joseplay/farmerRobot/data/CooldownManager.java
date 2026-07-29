package net.joseplay.farmerRobot.data;

import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class CooldownManager {
    private final Map<UUID, Long> cooldowns = new HashMap();

    public CooldownManager() {
    }

    public boolean isOnCooldown(UUID uuid) {
        long currentTime = System.currentTimeMillis();
        if (this.cooldowns.containsKey(uuid)) {
            long cooldownEnd = this.cooldowns.get(uuid);
            return currentTime < cooldownEnd;
        } else {
            return false;
        }
    }

    public void addCooldown(UUID uuid, int cooldownTime) {
        long cooldownEnd = System.currentTimeMillis() + (long) cooldownTime * 1000L;
        this.cooldowns.put(uuid, cooldownEnd);
    }

    public void removeCooldown(UUID uuid) {
        this.cooldowns.remove(uuid);
    }

    public int getRemainingCooldown(UUID uuid) {
        long currentTime = System.currentTimeMillis();
        if (this.cooldowns.containsKey(uuid)) {
            long cooldownEnd = this.cooldowns.get(uuid);
            if (currentTime < cooldownEnd) {
                return (int)((cooldownEnd - currentTime) / 1000L);
            }
        }

        return 0;
    }
}