package net.joseplay.farmerRobot.entities.implement;

import net.joseplay.farmerRobot.entities.FarmerBot;
import org.bukkit.Location;

import java.util.UUID;

public abstract class AbFarmerBot implements FarmerBot {
    public final UUID uuid;
    public final UUID ownerUuid;
    public Location location;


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
    public UUID ownerUUID() {
        return ownerUuid;
    }
}
