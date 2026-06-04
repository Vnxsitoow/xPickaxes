package com.vnx.xpickaxes.models;

import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;

import java.util.List;
import java.util.Map;
import java.util.Set;


public class PickaxeType {

    private final String id;
    private final String displayName;
    private final List<String> lore;
    private final Material material;
    private final int areaSize;
    private final double durabilityMultiplier;
    private final Map<Enchantment, Integer> enchantments;
    private final Set<PickaxeEffect> effects;
    private final String permission;
    private final boolean giveCommandEnabled;
    private final int customModelData;

    public PickaxeType(
            String id,
            String displayName,
            List<String> lore,
            Material material,
            int areaSize,
            double durabilityMultiplier,
            Map<Enchantment, Integer> enchantments,
            Set<PickaxeEffect> effects,
            String permission,
            boolean giveCommandEnabled,
            int customModelData
    ) {
        this.id = id;
        this.displayName = displayName;
        this.lore = lore;
        this.material = material;
        this.areaSize = areaSize;
        this.durabilityMultiplier = durabilityMultiplier;
        this.enchantments = enchantments;
        this.effects = effects;
        this.permission = permission;
        this.giveCommandEnabled = giveCommandEnabled;
        this.customModelData = customModelData;
    }

    public String getId() { return id; }
    public String getDisplayName() { return displayName; }
    public List<String> getLore() { return lore; }
    public Material getMaterial() { return material; }
    public int getAreaSize() { return areaSize; }
    public double getDurabilityMultiplier() { return durabilityMultiplier; }
    public Map<Enchantment, Integer> getEnchantments() { return enchantments; }
    public Set<PickaxeEffect> getEffects() { return effects; }
    public String getPermission() { return permission; }
    public boolean isGiveCommandEnabled() { return giveCommandEnabled; }
    public int getCustomModelData() { return customModelData; }
}
