package net.joseplay.farmerRobot.entities.implement;

import net.joseplay.farmerRobot.entities.FarmerBot;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.configuration.serialization.ConfigurationSerializable;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.UUID;

public abstract class AbFarmerBot implements FarmerBot {
    public int tickCooldown = 0;
    public final UUID uuid;
    public final UUID ownerUuid;
    public Location location;
    private int interval = 5 * 20;


    public AbFarmerBot(UUID uuid, UUID ownerUuid, Location location){
        this.uuid = uuid;
        this.ownerUuid = ownerUuid;
        this.location = location;
    }

    @Override
    public Location location() {
        return location;
    }

    @Override
    public UUID uuid() {
        return uuid;
    }

    @Override
    public void tickLogic() {
        if (tickCooldown > 0) {
            tickCooldown--;
            return;
        }

        // executa
        tick();

        tickCooldown = getInterval();
    }

    @Override
    public int getCooldown() {
        return tickCooldown;
    }

    @Override
    public void setCooldown(int ticks) {
        this.tickCooldown = ticks;
    }

    @Override
    public void decrementCooldown() {
        if (this.tickCooldown > 0) {
            this.tickCooldown--;
        }
    }

    @Override
    public int getInterval() {
        return interval;
    }

    public void setInterval(int interval) {
        this.interval = interval;
    }

    @Override
    public UUID ownerUUID() {
        return ownerUuid;
    }
}
