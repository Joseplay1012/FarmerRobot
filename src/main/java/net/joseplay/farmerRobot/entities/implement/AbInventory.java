package net.joseplay.farmerRobot.entities.implement;

import net.joseplay.farmerRobot.entities.FarmerBot;
import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public abstract class AbInventory extends AbFarmerBot {
    private List<ItemStack> items = new ArrayList<>();

    public AbInventory(UUID uuid, UUID ownerUuid, Location location) {
        super(uuid, ownerUuid, location);
    }

    public List<ItemStack> getItems() {
        return items;
    }

    public void setItems(List<ItemStack> items) {
        this.items = items;
    }
}
