package dev.itemstacker;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.plugin.java.JavaPlugin;

public class ItemStacker extends JavaPlugin {

    @Override
    public void onEnable() {
        // Ogni 40 tick (2 secondi, stesso rate di ItaliaShop) forza lo stacking
        // Gira DOPO ItaliaShop perché viene registrato dopo
        Bukkit.getScheduler().runTaskTimer(this, () -> {
            for (Player player : Bukkit.getOnlinePlayers()) {
                stackInventory(player);
            }
        }, 42L, 40L); // 42 = parte 2 tick DOPO ItaliaShop (che parte a 40)

        getLogger().info("ItemStacker abilitato!");
    }

    private void stackInventory(Player player) {
        PlayerInventory inv = player.getInventory();
        boolean changed = false;

        for (int i = 0; i < inv.getSize(); i++) {
            ItemStack source = inv.getItem(i);
            if (source == null || source.getType().isAir()) continue;
            if (source.getAmount() >= source.getMaxStackSize()) continue;

            // Cerca altri slot con lo stesso tipo e uniscili
            for (int j = i + 1; j < inv.getSize(); j++) {
                ItemStack target = inv.getItem(j);
                if (target == null || !target.isSimilar(source)) continue;

                int maxStack = source.getMaxStackSize();
                int total = source.getAmount() + target.getAmount();

                if (total <= maxStack) {
                    source.setAmount(total);
                    inv.setItem(j, null);
                    changed = true;
                } else {
                    int diff = maxStack - source.getAmount();
                    source.setAmount(maxStack);
                    target.setAmount(target.getAmount() - diff);
                    changed = true;
                }

                if (source.getAmount() >= source.getMaxStackSize()) break;
            }
        }

        if (changed) player.updateInventory();
    }
}
