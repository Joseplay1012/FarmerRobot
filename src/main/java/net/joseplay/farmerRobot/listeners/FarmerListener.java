package net.joseplay.farmerRobot.listeners;

import net.joseplay.allianceutils.Allianceutils;
import net.joseplay.farmerRobot.FarmerRobot;
import net.joseplay.farmerRobot.entities.FarmerBot;
import net.joseplay.farmerRobot.entities.implement.CollectBotImpl;
import net.joseplay.farmerRobot.entities.implement.FarmerBotImpl;
import net.joseplay.farmerRobot.gui.CollectBotGUI;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Entity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.*;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

import java.util.UUID;

public class FarmerListener implements Listener {
    private final FarmerRobot plugin = FarmerRobot.getInstance();

    public FarmerListener() {
    }

    private void handleBlockChange(Block block) {
        if (block == null) return;
        if (plugin.getFarmerRunnable() == null) return;

        for (FarmerBot bot : plugin.getFarmerRunnable().getActiveBots()) {
            if (bot instanceof FarmerBotImpl impl) {
                if (impl.isInRange(block)) {
                    impl.updateCacheAt(block);
                    impl.updateCacheAt(block.getRelative(BlockFace.UP));
                    impl.updateCacheAt(block.getRelative(BlockFace.DOWN));
                }
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockPlace(BlockPlaceEvent event) {
        handleBlockChange(event.getBlock());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        handleBlockChange(event.getBlock());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockGrow(BlockGrowEvent event) {
        handleBlockChange(event.getBlock());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockSpread(BlockSpreadEvent event) {
        handleBlockChange(event.getBlock());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockForm(BlockFormEvent event) {
        handleBlockChange(event.getBlock());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockFade(BlockFadeEvent event) {
        handleBlockChange(event.getBlock());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEntityChangeBlock(EntityChangeBlockEvent event) {
        handleBlockChange(event.getBlock());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (event.getClickedBlock() != null) {
            Block clicked = event.getClickedBlock();
            Bukkit.getScheduler().runTask(Allianceutils.getPlugin(), () -> handleBlockChange(clicked));
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onPlayerInteractAtEntity(PlayerInteractAtEntityEvent event) {
        Entity entity = event.getRightClicked();

        if (entity.hasMetadata(FarmerRobot.METADATA_KEY)){
            event.setCancelled(true);
        }

        if (entity.hasMetadata(FarmerRobot.FARMER_METADATA_KEY)){
            if (event.getPlayer().getInventory().getItemInMainHand().getType() == Material.STICK){
                ItemStack itemStack = event.getPlayer().getInventory().getItemInMainHand();

                if (itemStack.containsEnchantment(Enchantment.FLAME)){
                    if (FarmerRobot.getInstance().getFarmerManager() != null){
                        FarmerRobot.getInstance().getFarmerManager().stopFarmerBot(entity.getUniqueId());
                    }
                }
            }
        } else if (entity.hasMetadata(FarmerRobot.COLLECT_METADATA_KEY)){
            try {
                String uuidString = entity.getMetadata(FarmerRobot.COLLECT_METADATA_KEY).getFirst().asString();
                UUID uuid = UUID.fromString(uuidString);

                System.out.println(uuidString);

                CollectBotImpl bot = (CollectBotImpl) FarmerRobot.getInstance().getFarmerManager().getFarmerBot(uuid);

                if (bot == null) {
                    entity.remove();
                    return;
                }

                new CollectBotGUI(bot).open(event.getPlayer());
            } catch (Exception ignored){
                ignored.printStackTrace();
            }
        }
    }
}
