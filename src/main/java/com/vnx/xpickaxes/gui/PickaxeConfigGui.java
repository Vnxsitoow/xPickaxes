package com.vnx.xpickaxes.gui;

import com.vnx.xpickaxes.XPickaxes;
import com.vnx.xpickaxes.models.PickaxeEffect;
import com.vnx.xpickaxes.models.PickaxeType;
import com.vnx.xpickaxes.models.PlayerPickaxeData;
import com.vnx.xpickaxes.utils.ItemBuilder;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;


public class PickaxeConfigGui {

    public static final String GUI_TITLE_PREFIX = "§8[§bxPickaxes§8] §7";

    private final XPickaxes plugin;
    private final Player player;
    private final PickaxeType type;
    private final ItemStack pickaxeItem;
    private final PlayerPickaxeData data;

    private static final int SLOT_TOGGLE_AREA    = 10;
    private static final int SLOT_SIZE_3         = 20;
    private static final int SLOT_SIZE_5         = 21;
    private static final int SLOT_SIZE_7         = 22;
    private static final int SLOT_SIZE_9         = 23;
    private static final int SLOT_SIZE_RESET     = 24;
    private static final int SLOT_EFFECT_START   = 29; // 29..33 for effects
    private static final int SLOT_PICKAXE_SHOW   = 4;
    private static final int SLOT_CLOSE          = 49;
    private static final int SLOT_DISABLE_MENU   = 45; // bottom-left corner

    public PickaxeConfigGui(XPickaxes plugin, Player player, PickaxeType type, ItemStack pickaxeItem) {
        this.plugin = plugin;
        this.player = player;
        this.type = type;
        this.pickaxeItem = pickaxeItem;
        this.data = plugin.getPlayerDataManager().getData(player.getUniqueId());
    }

    public void open() {
        Inventory inv = Bukkit.createInventory(null, 54, GUI_TITLE_PREFIX + type.getDisplayName());
        populate(inv);
        player.openInventory(inv);
    }

    public void populate(Inventory inv) {
        ItemStack filler = new ItemBuilder(Material.GRAY_STAINED_GLASS_PANE).name(" ").build();
        for (int i = 0; i < 54; i++) inv.setItem(i, filler);

        inv.setItem(SLOT_PICKAXE_SHOW, pickaxeItem.clone());

        inv.setItem(13, new ItemBuilder(Material.ANVIL)
                .name("§b§lPickaxe Configuration")
                .lore(
                        "§7Type: §e" + type.getId(),
                        "§7Area Size: §e" + type.getAreaSize() + "x" + type.getAreaSize(),
                        "§7Effects: §e" + type.getEffects().size()
                )
                .hideAttributes()
                .build());

        boolean areaOn = data.isAreaMiningEnabled();
        inv.setItem(SLOT_TOGGLE_AREA, new ItemBuilder(areaOn ? Material.LIME_DYE : Material.GRAY_DYE)
                .name(areaOn ? "§a▶ Area Mining: ON" : "§c▶ Area Mining: OFF")
                .lore(
                        "§7Click to " + (areaOn ? "§cdisable" : "§aenable") + " §7area mining.",
                        "",
                        "§7When disabled, this pickaxe",
                        "§7behaves like a normal pickaxe."
                )
                .build());

        inv.setItem(19, new ItemBuilder(Material.COMPASS)
                .name("§e§lArea Size")
                .lore("§7Select custom area size.", "§7Default uses pickaxe setting.")
                .hideAttributes()
                .build());

        int currentSize = data.getCustomAreaSize() > 0 ? data.getCustomAreaSize() : type.getAreaSize();
        boolean canChangeSize = player.hasPermission("xpickaxes.size.change");

        inv.setItem(SLOT_SIZE_3, sizeButton(3, currentSize, canChangeSize));
        inv.setItem(SLOT_SIZE_5, sizeButton(5, currentSize, canChangeSize));
        inv.setItem(SLOT_SIZE_7, sizeButton(7, currentSize, canChangeSize));
        inv.setItem(SLOT_SIZE_9, sizeButton(9, currentSize, canChangeSize));

        inv.setItem(SLOT_SIZE_RESET, canChangeSize
                ? new ItemBuilder(Material.BARRIER)
                        .name("§cReset to Default")
                        .lore("§7Reset size to §e" + type.getAreaSize() + "x" + type.getAreaSize() + " §7(pickaxe default).")
                        .build()
                : new ItemBuilder(Material.BARRIER)
                        .name("§cReset to Default")
                        .lore("§c✗ You lack permission:", "§8xpickaxes.size.change")
                        .build());

        inv.setItem(28, new ItemBuilder(Material.NETHER_STAR)
                .name("§d§lSpecial Effects")
                .lore("§7Toggle effects on/off.")
                .hideAttributes()
                .build());

        List<PickaxeEffect> effects = new ArrayList<>(type.getEffects());
        for (int i = 0; i < effects.size() && i < 5; i++) {
            PickaxeEffect effect = effects.get(i);
            boolean hasPermission = player.hasPermission(effect.getPermission());
            boolean isDisabled = data.isEffectDisabled(effect);

            List<String> lore = new ArrayList<>();
            lore.add("§7" + (isDisabled ? "§cDisabled" : "§aEnabled"));
            lore.add("");
            if (!hasPermission) {
                lore.add("§c✗ You lack permission:");
                lore.add("§8" + effect.getPermission());
            } else {
                lore.add("§7Click to " + (isDisabled ? "§aenable" : "§cdisable") + "§7.");
            }

            Material mat = effectMaterial(effect, !isDisabled && hasPermission);
            inv.setItem(SLOT_EFFECT_START + i, new ItemBuilder(mat)
                    .name(effect.getDisplayName())
                    .lore(lore)
                    .hideAttributes()
                    .build());
        }

        inv.setItem(40, new ItemBuilder(Material.BOOK)
                .name("§f§lPickaxe Info")
                .lore(
                        "§7Name: " + type.getDisplayName(),
                        "§7Material: §e" + type.getMaterial().name(),
                        "§7Max Area: §e" + type.getAreaSize() + "x" + type.getAreaSize(),
                        "§7Durability Mult: §e" + type.getDurabilityMultiplier() + "x",
                        "",
                        "§7Permission: §8" + type.getPermission()
                )
                .build());

        inv.setItem(SLOT_DISABLE_MENU, new ItemBuilder(Material.STRUCTURE_VOID)
                .name("§4§l⚠ Disable Menu Access")
                .lore(
                        "§7Click to §cremove §7your access",
                        "§7to this GUI permanently.",
                        "",
                        "§8You will need an admin to",
                        "§8re-grant §7xpickaxes.menu §8to reopen it."
                )
                .build());

        inv.setItem(SLOT_CLOSE, new ItemBuilder(Material.RED_STAINED_GLASS_PANE)
                .name("§c§lClose")
                .lore("§7Click to close this menu.")
                .build());
    }

    private ItemStack sizeButton(int size, int currentSize, boolean hasPermission) {
        boolean selected = currentSize == size;
        if (!hasPermission) {
            return new ItemBuilder(Material.RED_STAINED_GLASS_PANE)
                    .name("§c§l" + size + "x" + size + " §8[Locked]")
                    .lore("§c✗ You lack permission:", "§8xpickaxes.size.change")
                    .build();
        }
        Material mat = selected ? Material.LIME_STAINED_GLASS_PANE : Material.WHITE_STAINED_GLASS_PANE;
        return new ItemBuilder(mat)
                .name((selected ? "§a§l" : "§7") + size + "x" + size)
                .lore(selected ? "§a✓ Currently selected" : "§7Click to select §e" + size + "x" + size + "§7 area.")
                .build();
    }

    private Material effectMaterial(PickaxeEffect effect, boolean active) {
        if (!active) return Material.RED_STAINED_GLASS_PANE;
        return switch (effect) {
            case AUTOSMELTING -> Material.FURNACE;
            case XRAY -> Material.SPYGLASS;
            case VEINMINER -> Material.EMERALD;
            case FORTUNE -> Material.DIAMOND;
        };
    }


    public static int getSlotToggleArea() { return SLOT_TOGGLE_AREA; }
    public static int getSlotSize3()      { return SLOT_SIZE_3; }
    public static int getSlotSize5()      { return SLOT_SIZE_5; }
    public static int getSlotSize7()      { return SLOT_SIZE_7; }
    public static int getSlotSize9()      { return SLOT_SIZE_9; }
    public static int getSlotSizeReset()  { return SLOT_SIZE_RESET; }
    public static int getSlotEffectStart(){ return SLOT_EFFECT_START; }
    public static int getSlotClose()      { return SLOT_CLOSE; }
    public static int getSlotDisableMenu(){ return SLOT_DISABLE_MENU; }
}
