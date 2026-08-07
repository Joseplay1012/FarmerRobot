package net.joseplay.farmerRobot.entities.implement;

import net.joseplay.farmerRobot.enums.RobotType;
import org.bukkit.Location;

import java.util.UUID;

public class CollectBotImpl extends AbInventory {
    public CollectBotImpl(UUID uuid, UUID ownerUuid, Location location) {
        super(uuid, ownerUuid, location);
    }

    @Override
    public RobotType type() {
        return RobotType.COLLECT;
    }

    @Override
    public void tick() {

    }

    @Override
    public void anim() {

    }

    @Override
    public void stop() {

    }

    @Override
    public void spawn() {

    }
}
