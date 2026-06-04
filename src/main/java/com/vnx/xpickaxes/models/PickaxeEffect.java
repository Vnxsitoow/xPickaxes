package com.vnx.xpickaxes.models;


public enum PickaxeEffect {


    AUTOSMELTING("Auto-Smelting", "§6🔥 Auto-Smelting", "xpickaxes.effect.autosmelting"),


    XRAY("Ore Highlight", "§b🔍 Ore Highlight", "xpickaxes.effect.xray"),


    VEINMINER("Vein Miner", "§a⛏ Vein Miner", "xpickaxes.effect.veinminer"),


    FORTUNE("Fortune Boost", "§d✨ Fortune Boost", "xpickaxes.effect.fortune");

    private final String name;
    private final String displayName;
    private final String permission;

    PickaxeEffect(String name, String displayName, String permission) {
        this.name = name;
        this.displayName = displayName;
        this.permission = permission;
    }

    public String getName() { return name; }
    public String getDisplayName() { return displayName; }
    public String getPermission() { return permission; }

    public static PickaxeEffect fromString(String str) {
        for (PickaxeEffect effect : values()) {
            if (effect.name().equalsIgnoreCase(str)) return effect;
        }
        return null;
    }
}
