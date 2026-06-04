package com.vnx.xpickaxes.listeners;

import com.vnx.xpickaxes.XPickaxes;
import com.vnx.xpickaxes.models.PickaxeType;
import com.vnx.xpickaxes.models.PlayerPickaxeData;
import com.vnx.xpickaxes.utils.AreaMineUtil;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;


public class PickaxeMineListener implements Listener {

    private final XPickaxes plugin;
    private final AreaMineUtil mineUtil;

    private final Set<UUID> processingPlayers = new HashSet<>();

    public PickaxeMineListener(XPickaxes plugin) {
        this.plugin = plugin;
        this.mineUtil = new AreaMineUtil(plugin);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();

        if (player.getGameMode() == GameMode.CREATIVE) return;

        if (processingPlayers.contains(player.getUniqueId())) return;

        ItemStack tool = player.getInventory().getItemInMainHand();
        PickaxeType type = plugin.getPickaxeManager().getPickaxeType(tool);
        if (type == null) return;

        if (!player.hasPermission(type.getPermission())) return;

        if (!plugin.getPickaxeManager().isAreaEnabled(tool)) return;

        PlayerPickaxeData data = plugin.getPlayerDataManager().getData(player.getUniqueId());
        if (!data.isAreaMiningEnabled()) return;

        processingPlayers.add(player.getUniqueId());
        try {
            mineUtil.mineArea(player, event.getBlock(), type, data, tool);
        } finally {
            processingPlayers.remove(player.getUniqueId());
        }
    }
}
