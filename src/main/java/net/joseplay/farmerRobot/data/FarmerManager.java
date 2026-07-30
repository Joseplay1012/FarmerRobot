package net.joseplay.farmerRobot.data;

import net.joseplay.farmerRobot.FarmerRobot;
import net.joseplay.farmerRobot.entities.FarmerBot;
import net.joseplay.farmerRobot.entities.implement.FarmerBotImpl;
import org.bukkit.Location;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class FarmerManager {
    private final Map<UUID, Set<UUID>> ownersMap = new ConcurrentHashMap<>();
    private final Map<UUID, FarmerBot> farmersBotsMap = new ConcurrentHashMap<>();

    public void spawnFarmer(Location location, Player player){

        FarmerBotImpl farmerBot = new FarmerBotImpl(UUID.randomUUID(), player.getUniqueId(), location, 10);

        ownersMap.computeIfAbsent(player.getUniqueId(), k -> ConcurrentHashMap.newKeySet())
                .add(farmerBot.uuid());


        farmersBotsMap.put(farmerBot.uuid(), farmerBot);

        farmerBot.spawn();

        if (FarmerRobot.getInstance().getFarmerRunnable() != null) {
            FarmerRobot.getInstance().getFarmerRunnable().registerBot(farmerBot);
        }
    }

    public void stopFarmerBot(UUID uuid){
        if (farmersBotsMap.get(uuid) != null) {

            FarmerBot farmerBot = farmersBotsMap.remove(uuid);
            farmerBot.stop();

            ownersMap.getOrDefault(farmerBot.ownerUUID(), new HashSet<>())
                    .removeIf(id -> Objects.equals(id, uuid));

            if (FarmerRobot.getInstance().getFarmerRunnable() != null) {
                FarmerRobot.getInstance().getFarmerRunnable().unregisterBot(uuid);
            }
        }
    }

    public FarmerBot getFarmerBot(UUID uuid){
        return farmersBotsMap.get(uuid);
    }

    public Set<UUID> getFarmersBots(UUID uuid){
        return ownersMap.getOrDefault(uuid, null);
    }

    public Collection<FarmerBot> getAll(){
        return farmersBotsMap.values();
    }

    public void stopAll(){
        for (Map.Entry<UUID, FarmerBot> entry : farmersBotsMap.entrySet()){
            stopFarmerBot(entry.getKey());
        }
    }

    private YamlConfiguration serialize(FarmerBot farmerBot){return null;}

}
