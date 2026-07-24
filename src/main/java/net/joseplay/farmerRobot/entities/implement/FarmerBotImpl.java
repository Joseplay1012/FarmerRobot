package net.joseplay.farmerRobot.entities.implement;

import net.joseplay.allianceutils.Statics.SkullApi;
import net.joseplay.farmerRobot.entities.FarmerBot;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.Ageable;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public class FarmerBotImpl extends AbFarmerBot {
    private Entity entity;
    private int size = 1;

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
    }

    private void spawnArmorStand(){
        if (entity != null) return;

        ArmorStand armorStand = location.getWorld().spawn(location, ArmorStand.class);
        armorStand.setVisible(false);
        armorStand.setMarker(true);
        armorStand.setInvulnerable(true);
        armorStand.setGravity(false);

        ItemStack skull = SkullApi.getSkull("a", List.of(), "http://textures.minecraft.net/texture/cecd5cc40356da77fd25572763e393617676710d3b610f65d6f5806246d97777");

        armorStand.setHelmet(skull);

        entity = armorStand;
    }

    @Override
    public void tick() {
        growPlants();
    }

    @Override
    public void anim() {
        spawnParticles();
        //spawnBordes();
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

    private void growPlants(){
        List<Block> ageables = getPlants();


        for (Block block : ageables){


            if (block.getBlockData() instanceof Ageable ageable){

                if (ageable.getAge() < ageable.getMaximumAge()){

                    ageable.setAge(ageable.getAge() + 1);
                    block.setBlockData(ageable);
                    spawnLine(block.getLocation(), Particle.END_ROD, 0.3);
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

    private void spawnParticles() {


        double x = ThreadLocalRandom.current().nextDouble(-2, 2);
        double y = ThreadLocalRandom.current().nextDouble(-2, 2);
        double z = ThreadLocalRandom.current().nextDouble(-2, 2);

        Location center = entity.getLocation().clone().add(0, 2, 0);


        entity.getWorld().spawnParticle(Particle.FIREWORK, center.add(x, y, z), 1, 0,0 ,0, 0);
    }

    private List<Block> getPlants(){
        List<Block> blocks = new ArrayList<>();
        Block center = location.getBlock();

        int current = 0;

        for (int y = -size; y <= size; y++) {
            for (int x = -size; x <= size; x++) {
                for (int z = -size; z <= size; z++) {
                    if (current >= 1) return blocks;

                    Block block = location.getWorld().getBlockAt(
                            center.getX() + x,
                            center.getY() + y,
                            center.getZ() + z);


                    if (block.getBlockData() instanceof Ageable ageable){
                        if (ageable.getAge() != ageable.getMaximumAge()) {
                            current++;
                            blocks.add(block);
                        }
                    }

                    if (block.getType() == Material.FARMLAND){

                        if (block.getRelative(BlockFace.UP).getType() == Material.AIR){
                            block.getRelative(BlockFace.UP).setType(Material.WHEAT);
                        }
                    }
                }
            }
        }

        return blocks;
    }
}
