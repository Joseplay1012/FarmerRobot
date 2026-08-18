package net.joseplay.farmerRobot.gui;

import net.joseplay.allianceutils.api.menu.SimpleMenu;
import net.joseplay.farmerRobot.entities.implement.CollectBotImpl;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;

public class CollectBotGUI extends SimpleMenu {
    private final CollectBotImpl bot;

    public CollectBotGUI(CollectBotImpl bot) {
        super(Rows.SIX_LINE, "Collect Bot Inventory's");
        this.bot = bot;
    }

    @Override
    public void onSetItems() {

        for (int i = 0; i < bot.getItems().size(); i++) {
            if (i > getInventory().getSize()) break;

            ItemStack item = bot.getItems().get(i);


            int finalI = i;
            addItem(item, event -> {
                setItem(event.getSlot(), null, e -> {});


                if (finalI <= bot.getItems().size()) {
                    try {
                        bot.getItems().remove(finalI);
                    } catch (IndexOutOfBoundsException e){}
                }

                Player p = (Player) event.getWhoClicked();

                p.getInventory().addItem(item);
                this.getInventory().clear();
                getItemsMap().clear();
                getActionsMap().clear();
                onSetItems();
            });
        }
    }
}
