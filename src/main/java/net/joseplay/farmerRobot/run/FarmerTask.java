package net.joseplay.farmerRobot.run;

import net.joseplay.farmerRobot.entities.FarmerBot;

public record FarmerTask(
        FarmerBot bot,
        long nextRun
) implements Comparable<FarmerTask> {

    @Override
    public int compareTo(FarmerTask other) {
        return Long.compare(this.nextRun, other.nextRun);
    }
}
