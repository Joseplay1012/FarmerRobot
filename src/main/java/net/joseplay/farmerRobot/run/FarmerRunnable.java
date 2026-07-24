package net.joseplay.farmerRobot.run;

import net.joseplay.farmerRobot.FarmerRobot;
import net.joseplay.farmerRobot.entities.FarmerBot;
import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;
import java.util.List;

public class FarmerRunnable extends BukkitRunnable {
    int index = 0;
    int perTick = 10;
    int currentTick = 0;
    private List<FarmerBot> bots = new ArrayList<>(FarmerRobot.getInstance().getFarmerManager().getAll());


    @Override
    public void run() {


        if (bots == null || bots.isEmpty()) {
            bots = new ArrayList<>(FarmerRobot.getInstance().getFarmerManager().getAll());
        }

        for (FarmerBot bot : bots){
            bot.anim();
        }

        if (currentTick >= (5 * 20)){
            currentTick = 0;
            for (int i = 0; i < perTick; i++){
                if (bots.isEmpty()) return;

                FarmerBot bot = bots.get(index);
                bot.tick();

                index = (index + 1) % bots.size();
            }

            bots = new ArrayList<>(FarmerRobot.getInstance().getFarmerManager().getAll());
        }
        currentTick++;
    }
}
