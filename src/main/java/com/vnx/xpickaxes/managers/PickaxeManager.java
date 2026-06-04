package com.vnx.xpickaxes.managers;

import com.vnx.xpickaxes.XPickaxes;
import com.vnx.xpickaxes.models.PickaxeEffect;
import com.vnx.xpickaxes.models.PickaxeType;
import com.vnx.xpickaxes.utils.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.*;
import java.util.stream.Collectors;


public class PickaxeManager {

    public static final String NBT_PICKAXE_ID = "xpickaxes_id";
    public static final String NBT_AREA_ENABLED = "xpickaxes_area_enabled";

    private final XPickaxes plugin;
    private final Map<String, PickaxeType> pickaxes = new LinkedHashMap<>();
    private NamespacedKey keyId;
    private NamespacedKey keyAreaEnabled;

    public PickaxeManager(XPickaxes plugin) {
        this.plugin = plugin;
        this.keyId = new NamespacedKey(plugin, NBT_PICKAXE_ID);
        this.keyAreaEnabled = new NamespacedKey(plugin, NBT_AREA_ENABLED);
    }

    public void load() {
        pickaxes.clear();
        ConfigurationSection section = plugin.getConfig().getConfigurationSection("pickaxes");
        if (section == null) return;

        for (String id : section.getKeys(false)) {
            ConfigurationSection ps = section.getConfigurationSection(id);
            if (ps == null || !ps.getBoolean("enabled", true)) continue;

            Material material = Material.getMaterial(ps.getString("material", "IRON_PICKAXE").toUpperCase());
            if (material == null) {
                plugin.log(java.util.logging.Level.WARNING, "Invalid material for pickaxe '" + id + "', skipping.");
                continue;
            }

            Map<Enchantment, Integer> enchants = new HashMap<>();
            ConfigurationSection enchSection = ps.getConfigurationSection("enchantments");
            if (enchSection != null) {
                for (String enchKey : enchSection.getKeys(false)) {
                    Enchantment ench = getEnchantment(enchKey);
                    if (ench != null) enchants.put(ench, enchSection.getInt(enchKey));
                }
            }

            Set<PickaxeEffect> effects = new HashSet<>();
            for (String effectStr : ps.getStringList("effects")) {
                PickaxeEffect effect = PickaxeEffect.fromString(effectStr);
                if (effect != null) effects.add(effect);
            }

            List<String> lore = ps.getStringList("lore").stream()
                    .map(s -> s.replace("&", "§"))
                    .collect(Collectors.toList());

            PickaxeType type = new PickaxeType(
                    id,
                    ps.getString("display-name", "&fUnnamed Pickaxe").replace("&", "§"),
                    lore,
                    material,
                    ps.getInt("area-size", 3),
                    ps.getDouble("durability-multiplier", 1.0),
                    enchants,
                    effects,
                    ps.getString("permission", "xpickaxes.use"),
                    ps.getBoolean("give-command-enabled", true),
                    ps.getInt("custom-model-data", 0)
            );

            pickaxes.put(id.toLowerCase(), type);
        }
    }


    public ItemStack buildItem(PickaxeType type) {
        ItemBuilder builder = new ItemBuilder(type.getMaterial())
                .name(type.getDisplayName())
                .lore(type.getLore());

        for (Map.Entry<Enchantment, Integer> entry : type.getEnchantments().entrySet()) {
            builder.enchant(entry.getKey(), entry.getValue());
        }

        if (type.getCustomModelData() > 0) {
            builder.customModelData(type.getCustomModelData());
        }

        ItemStack item = builder.build();
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.getPersistentDataContainer().set(keyId, PersistentDataType.STRING, type.getId());
            meta.getPersistentDataContainer().set(keyAreaEnabled, PersistentDataType.INTEGER, 1);
            item.setItemMeta(meta);
        }

        return item;
    }


    public String getPickaxeId(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return null;
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return null;
        return meta.getPersistentDataContainer().get(keyId, PersistentDataType.STRING);
    }


    public PickaxeType getPickaxeType(ItemStack item) {
        String id = getPickaxeId(item);
        if (id == null) return null;
        return pickaxes.get(id.toLowerCase());
    }


    public boolean isAreaEnabled(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return false;
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return false;
        Integer val = meta.getPersistentDataContainer().get(keyAreaEnabled, PersistentDataType.INTEGER);
        return val != null && val == 1;
    }


    public boolean toggleArea(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return false;
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return false;
        Integer current = meta.getPersistentDataContainer().get(keyAreaEnabled, PersistentDataType.INTEGER);
        boolean nowEnabled = current == null || current == 0;
        meta.getPersistentDataContainer().set(keyAreaEnabled, PersistentDataType.INTEGER, nowEnabled ? 1 : 0);
        item.setItemMeta(meta);
        return nowEnabled;
    }

    public Map<String, PickaxeType> getPickaxes() { return Collections.unmodifiableMap(pickaxes); }
    public PickaxeType getPickaxe(String id) { return pickaxes.get(id.toLowerCase()); }
    public int getPickaxeCount() { return pickaxes.size(); }
    public NamespacedKey getKeyId() { return keyId; }

    private Enchantment getEnchantment(String key) {
        Enchantment ench = Enchantment.getByKey(NamespacedKey.minecraft(key.toLowerCase()));
        if (ench != null) return ench;
        return Enchantment.getByName(key.toUpperCase());
    }
}
