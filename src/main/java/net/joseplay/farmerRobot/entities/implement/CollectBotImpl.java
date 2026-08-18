package net.joseplay.farmerRobot.entities.implement;

import net.joseplay.allianceutils.Allianceutils;
import net.joseplay.allianceutils.Statics.SkullApi;
import net.joseplay.farmerRobot.FarmerRobot;
import net.joseplay.farmerRobot.enums.RobotType;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;

import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

public class CollectBotImpl extends AbInventory {
    private Entity entity;
    private double radius;

    public CollectBotImpl(UUID uuid, UUID ownerUuid, Location location, double radius) {
        super(uuid, ownerUuid, location);
        this.radius = radius;
    }

    @Override
    public RobotType type() {
        return RobotType.COLLECT;
    }

    @Override
    public void tick() {
        pickupItems();
    }

    @Override
    public void anim() {
        if (location == null) return;

        double x = ThreadLocalRandom.current().nextDouble(-1, 1);
        double y = ThreadLocalRandom.current().nextDouble(-1, 1);
        double z = ThreadLocalRandom.current().nextDouble(-1, 1);


        location.getWorld().spawnParticle(Particle.BLOCK, location.clone().add(x, y, z), 1, 0, 0,0 ,0, Material.CHEST.createBlockData());
    }

    @Override
    public void stop() {
        if (entity != null){
            entity.remove();
        }
    }

    @Override
    public void spawn() {
        if (entity == null) {


            ArmorStand armorStand = location.getWorld().spawn(location, ArmorStand.class);


            armorStand.setVisible(false);
            armorStand.setInvulnerable(true);
            armorStand.setGravity(false);
            armorStand.setCustomNameVisible(true);

            armorStand.setMetadata(FarmerRobot.COLLECT_METADATA_KEY, new FixedMetadataValue(Allianceutils.getPlugin(), uuid.toString()));
            armorStand.setMetadata(FarmerRobot.METADATA_KEY, new FixedMetadataValue(Allianceutils.getPlugin(), uuid.toString()));

            ItemStack skull = new ItemStack(Material.CHEST);

            armorStand.setHelmet(skull);

            entity = armorStand;

        }
    }

    @Override
    public void tickLogic() {
        if (entity != null) {
            String color = "§a";

            entity.setCustomName("Cooldown: " + color + "" + tickCooldown + "§r ticks §eItems" + items.size());
        }

        super.tickLogic();
    }


    public void pickupItems(){
        List<Item> items = getNearbyItems();

        for (Item itemEntity : items){

            if (itemEntity.isValid()) {
                if (addItemToInventory(itemEntity.getItemStack())) {
                    itemEntity.remove();
                }
            }
        }

    }


    private List<Item> getNearbyItems(){

        List<Item> items = location.getWorld().getNearbyEntities(location, radius, radius, radius)
                .stream()
                .filter(e -> e instanceof Item)
                .filter(e -> e != null && e.isValid())
                .map(e -> (Item) e)
                .toList();

        return items;
    }

    public double getRadius() {
        return radius;
    }
}
