package net.joseplay.farmerRobot;

import net.joseplay.allianceutils.Allianceutils;
import net.joseplay.allianceutils.api.extensions.Alliance;
import net.joseplay.allianceutils.api.extensions.AlliancePlugin;
import net.joseplay.allianceutils.api.extensions.interfaces.AllianceCommandExecutor;
import net.joseplay.farmerRobot.data.FarmerManager;
import net.joseplay.farmerRobot.listeners.FarmerListener;
import net.joseplay.farmerRobot.run.FarmerRunnable;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

public final class FarmerRobot extends AlliancePlugin {
    private static FarmerManager farmerManager;
    private static FarmerRobot instance;
    private FarmerRunnable farmerRunnable;
    public static String METADATA_KEY = "FARMER_ROBOT";

    @Override
    public void onEnable(Allianceutils plugin) {
        instance = this;

        farmerManager = new FarmerManager();
        farmerRunnable = new FarmerRunnable();

        farmerManager.loadAll();

        getTaskManager().runTaskTimer(farmerRunnable, 0, 1);

        Alliance.getAllianceListenerManager().registerListener(this, new FarmerListener());

        Alliance.getAllianceCommandManager().registerCommand(this, new AllianceCommandExecutor() {
            @Override
            public String getName() {
                return "fmb";
            }

            @Override
            public List<String> alliances() {
                return List.of();
            }

            @Override
            public void execute(CommandSender commandSender, String[] strings) {
                if (farmerManager != null && commandSender instanceof Player player){
                    farmerManager.spawnFarmer(player.getLocation(), player);
                }
            }

            @Override
            public List<String> tabComplete(CommandSender commandSender, String[] strings) {
                return List.of();
            }
        });
    }

    @Override
    public void onDisable() {
        if (farmerManager != null){
            farmerManager.stopAll();
        }
    }

    public FarmerManager getFarmerManager() {
        return farmerManager;
    }

    public FarmerRunnable getFarmerRunnable() {
        return farmerRunnable;
    }

    public static FarmerRobot getInstance() {
        return instance;
    }
}
