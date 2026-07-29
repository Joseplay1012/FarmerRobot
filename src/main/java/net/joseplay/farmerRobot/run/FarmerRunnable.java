package net.joseplay.farmerRobot.run;

import net.joseplay.farmerRobot.FarmerRobot;
import net.joseplay.farmerRobot.entities.FarmerBot;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;
import java.util.List;

public class FarmerRunnable extends BukkitRunnable {

    private final FarmerRobot plugin = FarmerRobot.getInstance();
    private volatile List<FarmerBot> activeBots = new ArrayList<>();
    private final Object lock = new Object();
    private int registrationCounter = 0;

    public void registerBot(FarmerBot bot) {
        synchronized (lock) {
            List<FarmerBot> newBots = new ArrayList<>(activeBots);
            newBots.add(bot);

            // Deterministic distributed initial cooldown distribution
            int initialCooldown = (registrationCounter++) % bot.getInterval();
            bot.setCooldown(initialCooldown);

            this.activeBots = newBots;
        }
    }

    public void unregisterBot(java.util.UUID uuid) {
        synchronized (lock) {
            List<FarmerBot> newBots = new ArrayList<>(activeBots);
            newBots.removeIf(bot -> bot.uuid().equals(uuid));
            this.activeBots = newBots;
        }
    }

    public List<FarmerBot> getActiveBots() {
        return activeBots;
    }

    @Override
    public void run() {
        List<FarmerBot> bots = this.activeBots;
        if (bots.isEmpty()) {
            return;
        }

        // Process logic for each bot exactly once
        for (int i = 0; i < bots.size(); i++) {
            FarmerBot bot = bots.get(i);
            try {
                bot.tickLogic();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        // Process animations for each bot exactly once
        for (int i = 0; i < bots.size(); i++) {
            FarmerBot bot = bots.get(i);
            try {
                bot.anim();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}