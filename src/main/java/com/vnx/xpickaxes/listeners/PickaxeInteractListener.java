package com.vnx.xpickaxes.listeners;

import com.vnx.xpickaxes.XPickaxes;
import com.vnx.xpickaxes.gui.PickaxeConfigGui;
import com.vnx.xpickaxes.models.PickaxeType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;


public class PickaxeInteractListener implements Listener {

    private final XPickaxes plugin;

    public PickaxeInteractListener(XPickaxes plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_AIR
                && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        Player player = event.getPlayer();
        ItemStack item = player.getInventory().getItemInMainHand();
        if (item == null) return;


        PickaxeType type = plugin.getPickaxeManager().getPickaxeType(item);
        if (type == null) return;

        if (event.getAction() == Action.RIGHT_CLICK_AIR) {
            event.setCancelled(true);
        }
    }
}
