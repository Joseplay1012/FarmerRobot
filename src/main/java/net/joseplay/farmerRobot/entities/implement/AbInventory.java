package net.joseplay.farmerRobot.entities.implement;

import net.joseplay.farmerRobot.entities.FarmerBot;
import org.bukkit.Location;
import org.bukkit.entity.Item;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public abstract class AbInventory extends AbFarmerBot implements InventoryHolder {
    public List<ItemStack> items = new ArrayList<>();

    public AbInventory(UUID uuid, UUID ownerUuid, Location location) {
        super(uuid, ownerUuid, location);
    }

    public List<ItemStack> getItems() {
        return items;
    }

    public boolean addItemToInventory(ItemStack itemStack){

        if (items.size() >= 54) return false;

        ItemStack item = null;

        int currentIndex = 0;
        for (int i = 0; i < items.size(); i++) {
            currentIndex = i;
            ItemStack item1 = items.get(i);

            if (item1.isSimilar(itemStack) && item1.getAmount() < 63){
                item = item1;
                break;
            }
        }


        if (item == null){
            items.add(itemStack);
            return true;
        }

        if (item.getAmount() == item.getMaxStackSize()){
            items.add(itemStack);
            return true;
        }


        if (item.getAmount() == 64){
            items.add(itemStack);
            return true;
        }

        int amount = Math.min(item.getMaxStackSize(), item.getAmount() + itemStack.getAmount());
        item.setAmount(amount);

        items.remove(currentIndex);
        items.add(item);

        return true;
    }

    public void setItems(List<ItemStack> items) {
        this.items = items;
    }
}
