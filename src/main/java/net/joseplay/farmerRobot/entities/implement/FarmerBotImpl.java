package net.joseplay.farmerRobot.entities.implement;

import net.joseplay.allianceutils.Allianceutils;
import net.joseplay.allianceutils.Statics.SkullApi;
import net.joseplay.farmerRobot.entities.FarmerBot;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.Ageable;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public class FarmerBotImpl extends AbFarmerBot {
    private Entity entity;
    private int size = 1;
    private boolean isRuturned = false;
    private final Set<BlockPos> targetBlocks = new LinkedHashSet<>();
    private int animationTick = 0;

    public FarmerBotImpl(UUID uuid, UUID ownerUuid, Location location, int size) {
        super(uuid, ownerUuid, location);

        if (size > 1){
            this.size = size;
        }
    }

    @Override
    public void spawn() {
        Location loc = location;

        loc.add(0, 5, 0);

        location = loc;


        spawnArmorStand();
        scanVolume();
    }

    private void spawnArmorStand(){
        if (entity != null) return;

        ArmorStand armorStand = location.getWorld().spawn(location, ArmorStand.class);
        armorStand.setVisible(false);
        armorStand.setMarker(true);
        armorStand.setInvulnerable(true);
        armorStand.setGravity(false);
        armorStand.setCustomNameVisible(true);

        ItemStack skull = SkullApi.getSkull("a", java.util.List.of(), "http://textures.minecraft.net/texture/cecd5cc40356da77fd25572763e393617676710d3b610f65d6f5806246d97777");

        armorStand.setHelmet(skull);

        entity = armorStand;
    }

    @Override
    public void tick() {
        growPlants();
    }

    @Override
    public void tickLogic() {
        if (entity != null) {
            entity.setCustomName("Cooldown: " + tickCooldown + " ticks");
        }
        super.tickLogic();
    }

    @Override
    public void anim() {
        if (entity == null) return;
        animationTick++;

        Location base = entity.getLocation().clone();

        // Farmer watering animation: drip water drops from sides as if watering crops
        if (animationTick % 4 == 0) {
            double angle = animationTick * 0.4;
            double radius = 0.4;
            double x = Math.cos(angle) * radius;
            double z = Math.sin(angle) * radius;
            
            // Drip water particles falling down
            base.getWorld().spawnParticle(Particle.DRIPPING_WATER, base.clone().add(x, 1.2, z), 1, 0, 0, 0, 0);
        }

        // Tilling/Soil particles: compost crumbs popping from the ground under the bot
        if (animationTick % 6 == 0) {
            double rx = ThreadLocalRandom.current().nextDouble(-0.6, 0.6);
            double rz = ThreadLocalRandom.current().nextDouble(-0.6, 0.6);
            base.getWorld().spawnParticle(Particle.COMPOSTER, base.clone().add(rx, 0.1, rz), 1, 0.05, 0.05, 0.05, 0.01);
        }
    }

    @Override
    public void stop() {
        if (entity != null){
            entity.remove();
        }
    }

    public int getSize() {
        return size;
    }

    private void returnToSpawn(){
        if (isRuturned) return;

        Bukkit.getScheduler().runTaskLater(Allianceutils.getPlugin(), () -> {
            if (entity != null) {

                entity.teleport(location);
                isRuturned = false;
            }
        }, 2 * 20);

        isRuturned = true;
    }

    private void growPlants(){
        if (!isChunkLoaded()) return;

        BlockPos targetPos = null;
        Block block = null;

        Iterator<BlockPos> iterator = targetBlocks.iterator();
        while (iterator.hasNext()) {
            BlockPos pos = iterator.next();
            Block b = location.getWorld().getBlockAt(pos.x(), pos.y(), pos.z());
            if (isTargetBlock(b)) {
                targetPos = pos;
                block = b;
                break;
            } else {
                iterator.remove(); // Stale cache entry, remove it
            }
        }

        if (block == null) {
            return;
        }

        // Check if it's FARMLAND and the block above is AIR, we plant it
        if (block.getType().isAir() && block.getRelative(BlockFace.DOWN).getType() == Material.FARMLAND) {

            // Teleport to crop location
            if (entity != null) {
                entity.teleport(block.getLocation().clone().add(0.5, 0, 0.5));
                // Compost particle burst representing planting seeds
                block.getWorld().spawnParticle(Particle.COMPOSTER, block.getLocation().clone().add(0.5, 0.2, 0.5), 10, 0.25, 0.1, 0.25, 0.02);
                returnToSpawn();
            }

            block.setType(Material.WHEAT);
            targetBlocks.remove(targetPos);
            targetBlocks.add(targetPos); // Add it back as wheat of age 0
            return;
        }

        // Check if it's a crop that can be grown
        if (block.getBlockData() instanceof Ageable ageable) {
            if (ageable.getAge() < ageable.getMaximumAge()) {

                // Teleport to crop location
                if (entity != null) {
                    entity.teleport(block.getLocation().clone().add(0.5, 0, 0.5));
                    // Happy villager sparkles representing plant growth
                    block.getWorld().spawnParticle(Particle.HAPPY_VILLAGER, block.getLocation().clone().add(0.5, 0.5, 0.5), 12, 0.25, 0.25, 0.25, 0.05);
                    returnToSpawn();
                }

                ageable.setAge(ageable.getAge() + 1);
                block.setBlockData(ageable);

                targetBlocks.remove(targetPos);
                if (ageable.getAge() < ageable.getMaximumAge()) {
                    targetBlocks.add(targetPos);
                }
            }
        }
    }

    private void spawnLine(Location block, Particle particle, double spacing){
        if (!block.getWorld().equals(location.getWorld())) return;

        block = block.clone().add(0.5, 0.5, 0.5);
        Location start = entity.getLocation().clone().add(0, 2, 0);

        Vector direction = block.toVector().subtract(start.toVector());
        double distence = direction.length();

        direction.normalize().multiply(spacing);

        Location current = start.clone();

        for (double traveled = 0; traveled < distence; traveled += spacing){
            location.getWorld().spawnParticle(
                    particle,
                    current,
                    1,
                    0,0,0,
                    0
            );

            current.add(direction);
        }
    }


    private void spawnBordes(){
        for (int y = -size; y <= size; y++) {
            for (int x = -size; x <= size; x++) {
                for (int z = -size; z <= size; z++) {

                    Location loc = location.clone().add(x, y, z);

                    if (x == size || y == size || z == size ||
                    x == -size || y == -size || z == -size){
                        loc.getWorld().spawnParticle(Particle.COMPOSTER, loc, 1, 0, 0,0 ,0);
                    }
                }
            }
        }
    }


    private boolean isChunkLoaded() {
        return location.getWorld().isChunkLoaded(location.getBlockX() >> 4, location.getBlockZ() >> 4);
    }

    public boolean isTargetBlock(Block block) {
        if (block == null) return false;
        if (block.getBlockData() instanceof Ageable ageable) {
            return ageable.getAge() < ageable.getMaximumAge();
        }
        if (block.getType().isAir()) {
            return block.getRelative(BlockFace.DOWN).getType() == Material.FARMLAND;
        }
        return false;
    }

    public void scanVolume() {
        targetBlocks.clear();
        if (!isChunkLoaded()) return;

        World world = location.getWorld();
        int cx = location.getBlockX();
        int cy = location.getBlockY();
        int cz = location.getBlockZ();

        for (int y = -size; y <= size; y++) {
            for (int x = -size; x <= size; x++) {
                for (int z = -size; z <= size; z++) {
                    Block block = world.getBlockAt(cx + x, cy + y, cz + z);
                    if (isTargetBlock(block)) {
                        targetBlocks.add(new BlockPos(cx + x, cy + y, cz + z));
                    }
                }
            }
        }
    }

    public boolean isInRange(Block block) {
        int bx = block.getX();
        int by = block.getY();
        int bz = block.getZ();
        int cx = location.getBlockX();
        int cy = location.getBlockY();
        int cz = location.getBlockZ();
        return bx >= cx - size && bx <= cx + size &&
               by >= cy - size && by <= cy + size &&
               bz >= cz - size && bz <= cz + size;
    }

    public void updateCacheAt(Block block) {
        BlockPos pos = new BlockPos(block.getX(), block.getY(), block.getZ());
        if (isTargetBlock(block)) {
            targetBlocks.add(pos);
        } else {
            targetBlocks.remove(pos);
        }
    }

    public record BlockPos(int x, int y, int z) {}
}
