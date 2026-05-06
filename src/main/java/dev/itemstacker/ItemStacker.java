package dev.itemstacker;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.plugin.java.JavaPlugin;

public class ItemStacker extends JavaPlugin implements Listener {

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
        getLogger().info("ItemStacker abilitato!");
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPickup(EntityPickupItemEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;

        ItemStack picked = event.getItem().getItemStack().clone();
        PlayerInventory inv = player.getInventory();

        // Cerca slot esistente con lo stesso tipo e stacka
        for (int i = 0; i < inv.getSize(); i++) {
            ItemStack slot = inv.getItem(i);
            if (slot == null) continue;
            if (!slot.isSimilar(picked)) continue;

            int maxStack = slot.getMaxStackSize();
            int current  = slot.getAmount();
            int toAdd    = picked.getAmount();

            if (current >= maxStack) continue;

            int canAdd = maxStack - current;
            if (toAdd <= canAdd) {
                slot.setAmount(current + toAdd);
                event.getItem().remove();
                event.setCancelled(true);
                return;
            } else {
                slot.setAmount(maxStack);
                picked.setAmount(toAdd - canAdd);
            }
        }

        // Se rimane qualcosa che non è stato stackato lascia fare a Minecraft
    }
}
