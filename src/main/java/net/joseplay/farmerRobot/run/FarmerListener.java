package net.joseplay.farmerRobot.run;

import net.joseplay.allianceutils.Allianceutils;
import net.joseplay.farmerRobot.FarmerRobot;
import net.joseplay.farmerRobot.entities.FarmerBot;
import net.joseplay.farmerRobot.entities.implement.FarmerBotImpl;
import org.bukkit.Bukkit;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.*;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.player.PlayerInteractEvent;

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
}
