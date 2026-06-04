package com.vnx.xpickaxes.listeners;

import com.vnx.xpickaxes.XPickaxes;
import com.vnx.xpickaxes.gui.PickaxeConfigGui;
import com.vnx.xpickaxes.models.PickaxeEffect;
import com.vnx.xpickaxes.models.PickaxeType;
import com.vnx.xpickaxes.models.PlayerPickaxeData;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;


public class GuiListener implements Listener {

    private final XPickaxes plugin;

    public GuiListener(XPickaxes plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;

        String title = event.getView().getTitle();
        if (!title.startsWith(PickaxeConfigGui.GUI_TITLE_PREFIX)) return;

        event.setCancelled(true);
        if (event.getCurrentItem() == null) return;

        int slot = event.getRawSlot();
        if (slot >= event.getView().getTopInventory().getSize()) return;

        String pickaxeName = title.replace(PickaxeConfigGui.GUI_TITLE_PREFIX, "");
        PickaxeType type = findTypeByDisplayName(pickaxeName);
        if (type == null) return;

        PlayerPickaxeData data = plugin.getPlayerDataManager().getData(player.getUniqueId());
        ItemStack tool = findPickaxeInHand(player, type);

        if (slot == PickaxeConfigGui.getSlotDisableMenu()) {
            player.closeInventory();

            player.addAttachment(plugin, "xpickaxes.menu", false);
            player.sendMessage(plugin.getConfigManager().getPrefix()
                    + "§cYou have disabled your GUI access. Ask an admin to restore it.");
            sound(player, Sound.BLOCK_NOTE_BLOCK_BASS, 1f, 0.5f);
            return;
        }

        if (slot == PickaxeConfigGui.getSlotClose()) {
            player.closeInventory();
            sound(player, Sound.BLOCK_CHEST_CLOSE, 0.5f, 1.0f);
            return;
        }

        if (slot == PickaxeConfigGui.getSlotToggleArea()) {
            data.setAreaMiningEnabled(!data.isAreaMiningEnabled());
            if (tool != null) plugin.getPickaxeManager().toggleArea(tool);
            refresh(player, type, tool);
            String key = data.isAreaMiningEnabled() ? "area-mining-enabled" : "area-mining-disabled";
            player.sendMessage(plugin.getConfigManager().getMessage(key));
            sound(player, data.isAreaMiningEnabled() ? Sound.BLOCK_NOTE_BLOCK_PLING : Sound.BLOCK_NOTE_BLOCK_BASS, 1f, 1f);
            return;
        }

        if (slot == PickaxeConfigGui.getSlotSize3()
                || slot == PickaxeConfigGui.getSlotSize5()
                || slot == PickaxeConfigGui.getSlotSize7()
                || slot == PickaxeConfigGui.getSlotSize9()
                || slot == PickaxeConfigGui.getSlotSizeReset()) {

            if (!player.hasPermission("xpickaxes.size.change")) {
                player.sendMessage(plugin.getConfigManager().getMessage("no-permission"));
                sound(player, Sound.BLOCK_NOTE_BLOCK_BASS, 0.5f, 0.5f);
                return;
            }

            if (slot == PickaxeConfigGui.getSlotSize3())    { setSize(player, data, type, tool, 3); return; }
            if (slot == PickaxeConfigGui.getSlotSize5())    { setSize(player, data, type, tool, 5); return; }
            if (slot == PickaxeConfigGui.getSlotSize7())    { setSize(player, data, type, tool, 7); return; }
            if (slot == PickaxeConfigGui.getSlotSize9())    { setSize(player, data, type, tool, 9); return; }
            if (slot == PickaxeConfigGui.getSlotSizeReset()) {
                data.setCustomAreaSize(-1);
                refresh(player, type, tool);
                sound(player, Sound.BLOCK_NOTE_BLOCK_BELL, 1f, 1.2f);
                return;
            }
        }

        int effectBase = PickaxeConfigGui.getSlotEffectStart();
        List<PickaxeEffect> effects = new ArrayList<>(type.getEffects());
        for (int i = 0; i < effects.size() && i < 5; i++) {
            if (slot == effectBase + i) {
                PickaxeEffect effect = effects.get(i);
                if (!player.hasPermission(effect.getPermission())) {
                    player.sendMessage(plugin.getConfigManager().getMessage("no-permission"));
                    sound(player, Sound.BLOCK_NOTE_BLOCK_BASS, 0.5f, 0.5f);
                    return;
                }
                data.toggleEffect(effect);
                boolean nowEnabled = !data.isEffectDisabled(effect);
                String msg = plugin.getConfigManager().getMessage(
                        nowEnabled ? "effect-toggled-on" : "effect-toggled-off",
                        "{effect}", effect.getName()
                );
                player.sendMessage(msg);
                refresh(player, type, tool);
                sound(player, Sound.BLOCK_NOTE_BLOCK_PLING, 1f, nowEnabled ? 1.5f : 0.8f);
                return;
            }
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
    }


    private void setSize(Player player, PlayerPickaxeData data, PickaxeType type, ItemStack tool, int size) {
        data.setCustomAreaSize(size);
        refresh(player, type, tool);
        sound(player, Sound.BLOCK_NOTE_BLOCK_BELL, 1f, 1f);
    }

    private void refresh(Player player, PickaxeType type, ItemStack tool) {
        if (player.getOpenInventory() == null) return;
        new PickaxeConfigGui(plugin, player, type, tool != null ? tool : plugin.getPickaxeManager().buildItem(type))
                .populate(player.getOpenInventory().getTopInventory());
    }

    private PickaxeType findTypeByDisplayName(String displayName) {
        for (PickaxeType t : plugin.getPickaxeManager().getPickaxes().values()) {
            if (t.getDisplayName().equals(displayName)) return t;
        }
        return null;
    }

    private ItemStack findPickaxeInHand(Player player, PickaxeType type) {
        ItemStack main = player.getInventory().getItemInMainHand();
        if (plugin.getPickaxeManager().getPickaxeType(main) != null) return main;
        ItemStack off = player.getInventory().getItemInOffHand();
        if (plugin.getPickaxeManager().getPickaxeType(off) != null) return off;
        return null;
    }

    private void sound(Player player, Sound sound, float volume, float pitch) {
        if (plugin.getConfigManager().isSoundsEnabled()) {
            player.playSound(player.getLocation(), sound, volume, pitch);
        }
    }
}
