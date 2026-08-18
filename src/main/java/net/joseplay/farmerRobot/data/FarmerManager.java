package net.joseplay.farmerRobot.data;

import net.joseplay.farmerRobot.FarmerRobot;
import net.joseplay.farmerRobot.entities.FarmerBot;
import net.joseplay.farmerRobot.entities.implement.AbFarmerBot;
import net.joseplay.farmerRobot.entities.implement.AbInventory;
import net.joseplay.farmerRobot.entities.implement.CollectBotImpl;
import net.joseplay.farmerRobot.entities.implement.FarmerBotImpl;
import net.joseplay.farmerRobot.enums.RobotType;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class FarmerManager {
    private final Map<UUID, Set<UUID>> ownersMap = new ConcurrentHashMap<>();
    private final Map<UUID, FarmerBot> farmersBotsMap = new ConcurrentHashMap<>();

    public void spawnFarmer(Location location, Player player, RobotType type){

        location = location.clone().add(0, 5, 0);

        FarmerBot farmerBot = null;

        if (type.equals(RobotType.FARMER)){
            farmerBot = new FarmerBotImpl(UUID.randomUUID(), player.getUniqueId(), location, 10);
        } else if (type.equals(RobotType.COLLECT)) {
            farmerBot = new CollectBotImpl(UUID.randomUUID(), player.getUniqueId(), location, 10);
        }

        ownersMap.computeIfAbsent(player.getUniqueId(), k -> ConcurrentHashMap.newKeySet())
                .add(farmerBot.uuid());


        farmersBotsMap.put(farmerBot.uuid(), farmerBot);

        farmerBot.spawn();

        if (FarmerRobot.getInstance().getFarmerRunnable() != null) {
            FarmerRobot.getInstance().getFarmerRunnable().registerBot(farmerBot);
        }
    }

    public void addBot(FarmerBot bot){

        if (bot == null) return;

        ownersMap.computeIfAbsent(bot.uuid(), k -> ConcurrentHashMap.newKeySet())
                .add(bot.uuid());

        farmersBotsMap.put(bot.uuid(), bot);

        bot.spawn();

        if (FarmerRobot.getInstance().getFarmerRunnable() != null) {
            FarmerRobot.getInstance().getFarmerRunnable().registerBot(bot);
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
        saveAll();

        for (Map.Entry<UUID, FarmerBot> entry : farmersBotsMap.entrySet()){
            stopFarmerBot(entry.getKey());
        }
    }

    public void saveAll(){

        File saveFile = new File(FarmerRobot.getInstance().getDataFolder(), "robots.yml");
        YamlConfiguration configuration = YamlConfiguration.loadConfiguration(saveFile);

        for (Map.Entry<UUID, FarmerBot> entry : farmersBotsMap.entrySet()) {
            UUID uuid = entry.getKey();
            FarmerBot farmerBot = entry.getValue();

            YamlConfiguration config = serialize(farmerBot);

            configuration.set("robots." + uuid.toString(), config);
        }

        try {
            configuration.save(saveFile);
        } catch (IOException e) {
            e.printStackTrace();
        }

    }

    public void loadAll(){
        File saveFile = new File(FarmerRobot.getInstance().getDataFolder(), "robots.yml");

        if (!saveFile.exists()) return;

        YamlConfiguration configuration = YamlConfiguration.loadConfiguration(saveFile);

        if (configuration.contains("robots")){
            ConfigurationSection section = configuration.getConfigurationSection("robots");

            for (String key : section.getKeys(false)){

                FarmerBot bot = deserialize(section.getConfigurationSection(key));

                if (bot != null){
                    addBot(bot);
                }

            }

        }


        saveFile.delete();
    }

    private YamlConfiguration serialize(FarmerBot farmerBot){
        YamlConfiguration config = new YamlConfiguration();

        config.set("uuid", farmerBot.uuid().toString());
        config.set("ownerUuid", farmerBot.ownerUUID().toString());
        config.set("location", farmerBot.location());
        config.set("type", farmerBot.type().toString());
        config.set("interval", farmerBot.getInterval());


        if (farmerBot.type().equals(RobotType.COLLECT) && farmerBot instanceof AbInventory inv){
            for (int i = 0; i < inv.getItems().size(); i++) {
                ItemStack itemStack = inv.getItems().get(i);

                config.set("items." + i, itemStack);
            }
        } else if (farmerBot.type().equals(RobotType.FARMER) && farmerBot instanceof FarmerBotImpl impl){
            config.set("size", impl.getSize());
        } else if (farmerBot.type().equals(RobotType.COLLECT) && farmerBot instanceof CollectBotImpl cb){
            config.set("radius", cb.getRadius());
        }

        return config;
    }

    private FarmerBot deserialize(ConfigurationSection config){
        UUID uuid = UUID.fromString(config.getString("uuid"));
        UUID ownerUuid = UUID.fromString(config.getString("ownerUuid"));

        Location location = config.getLocation("location");
        RobotType type = RobotType.valueOf(config.getString("type"));
        int interval = config.getInt("interval");


        if (location == null) return null;

        if (type.equals(RobotType.FARMER)){
            int size = config.getInt("size");

            FarmerBotImpl bot = new FarmerBotImpl(uuid, ownerUuid, location, size);
            bot.setInterval(interval);

            return bot;
        } else if (type.equals(RobotType.COLLECT)){
            List<ItemStack> items = new ArrayList<>();

            if (config.contains("items")){

                for (String key : config.getConfigurationSection("items").getKeys(false)){
                    ItemStack itemStack = config.getItemStack("items." + key);

                    if (itemStack != null) items.add(itemStack);
                }

            }

            CollectBotImpl bot = new CollectBotImpl(uuid, ownerUuid, location, 10);

            bot.setItems(items);
            bot.setInterval(interval);

            return bot;
        }

        return null;
    }
}
