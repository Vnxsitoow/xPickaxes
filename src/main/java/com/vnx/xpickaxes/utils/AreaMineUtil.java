package com.vnx.xpickaxes.utils;

import com.vnx.xpickaxes.XPickaxes;
import com.vnx.xpickaxes.models.PickaxeEffect;
import com.vnx.xpickaxes.models.PickaxeType;
import com.vnx.xpickaxes.models.PlayerPickaxeData;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.*;


public class AreaMineUtil {

    private static final int VEIN_MAX_BLOCKS = 64;

    private final XPickaxes plugin;

    private static final Set<Material> ORE_MATERIALS = new HashSet<>(Arrays.asList(
            Material.COAL_ORE, Material.DEEPSLATE_COAL_ORE,
            Material.IRON_ORE, Material.DEEPSLATE_IRON_ORE,
            Material.COPPER_ORE, Material.DEEPSLATE_COPPER_ORE,
            Material.GOLD_ORE, Material.DEEPSLATE_GOLD_ORE,
            Material.LAPIS_ORE, Material.DEEPSLATE_LAPIS_ORE,
            Material.REDSTONE_ORE, Material.DEEPSLATE_REDSTONE_ORE,
            Material.EMERALD_ORE, Material.DEEPSLATE_EMERALD_ORE,
            Material.DIAMOND_ORE, Material.DEEPSLATE_DIAMOND_ORE,
            Material.NETHER_GOLD_ORE, Material.NETHER_QUARTZ_ORE,
            Material.ANCIENT_DEBRIS
    ));

    public AreaMineUtil(XPickaxes plugin) {
        this.plugin = plugin;
    }


    public void mineArea(Player player, Block targetBlock, PickaxeType type, PlayerPickaxeData data, ItemStack tool) {
        Set<Material> blacklist = plugin.getConfigManager().getBlacklistedBlocks();
        if (blacklist.contains(targetBlock.getType())) return;

        int size = data.getCustomAreaSize() > 0 ? data.getCustomAreaSize() : type.getAreaSize();
        int radius = (size - 1) / 2;

        BlockFace face = getTargetFace(player);
        List<Block> toMine = getAreaBlocks(targetBlock, face, radius);

        if (type.getEffects().contains(PickaxeEffect.VEINMINER)
                && !data.isEffectDisabled(PickaxeEffect.VEINMINER)
                && player.hasPermission(PickaxeEffect.VEINMINER.getPermission())
                && ORE_MATERIALS.contains(targetBlock.getType())) {
            toMine = getVeinBlocks(targetBlock, VEIN_MAX_BLOCKS);
        }

        boolean autoSmelt = type.getEffects().contains(PickaxeEffect.AUTOSMELTING)
                && !data.isEffectDisabled(PickaxeEffect.AUTOSMELTING)
                && player.hasPermission(PickaxeEffect.AUTOSMELTING.getPermission());

        boolean fortuneBoost = type.getEffects().contains(PickaxeEffect.FORTUNE)
                && !data.isEffectDisabled(PickaxeEffect.FORTUNE)
                && player.hasPermission(PickaxeEffect.FORTUNE.getPermission());

        Map<Material, Material> smeltMap = plugin.getConfigManager().getSmeltMap();
        Location center = targetBlock.getLocation().add(0.5, 0.5, 0.5);

        for (Block block : toMine) {
            if (block.equals(targetBlock)) continue; // already broken by event
            if (blacklist.contains(block.getType())) continue;
            if (block.getType() == Material.AIR || block.getType() == Material.CAVE_AIR) continue;


            Material originalType = block.getType();

            if (autoSmelt && smeltMap.containsKey(originalType)) {
                block.setType(Material.AIR);
                ItemStack drop = new ItemStack(smeltMap.get(originalType));
                dropOrGive(player, drop, block.getLocation());
            } else if (fortuneBoost) {
                Collection<ItemStack> drops = block.getDrops(tool);
                block.setType(Material.AIR);
                for (ItemStack drop : drops) {
                    drop.setAmount(Math.min(drop.getAmount() + (int)(drop.getAmount() * 0.5), drop.getMaxStackSize()));
                    dropOrGive(player, drop, block.getLocation());
                }
            } else {
                block.breakNaturally(tool);
            }

            damageTool(player, tool, type);
        }

        if (plugin.getConfigManager().isParticlesEnabled()) {
            player.getWorld().spawnParticle(Particle.BLOCK_CRACK, center,
                    20, 0.5, 0.5, 0.5, 0.1, targetBlock.getBlockData());
        }
        if (plugin.getConfigManager().isSoundsEnabled()) {
            player.getWorld().playSound(center, Sound.BLOCK_STONE_BREAK, 0.6f, 1.0f);
        }
    }


    private List<Block> getAreaBlocks(Block center, BlockFace face, int radius) {
        List<Block> blocks = new ArrayList<>();
        World world = center.getWorld();
        int cx = center.getX(), cy = center.getY(), cz = center.getZ();

        for (int a = -radius; a <= radius; a++) {
            for (int b = -radius; b <= radius; b++) {
                Block block;
                switch (face) {
                    case NORTH:
                    case SOUTH:
                        block = world.getBlockAt(cx + a, cy + b, cz);
                        break;
                    case EAST:
                    case WEST:
                        block = world.getBlockAt(cx, cy + b, cz + a);
                        break;
                    default:
                        block = world.getBlockAt(cx + a, cy, cz + b);
                        break;
                }
                blocks.add(block);
            }
        }
        return blocks;
    }

    private List<Block> getVeinBlocks(Block start, int maxBlocks) {
        Material oreType = start.getType();
        List<Block> vein = new ArrayList<>();
        Queue<Block> queue = new LinkedList<>();
        Set<Location> visited = new HashSet<>();

        queue.add(start);
        visited.add(start.getLocation());

        while (!queue.isEmpty() && vein.size() < maxBlocks) {
            Block current = queue.poll();
            vein.add(current);

            for (BlockFace f : BlockFace.values()) {
                Block neighbor = current.getRelative(f);
                if (!visited.contains(neighbor.getLocation()) && neighbor.getType() == oreType) {
                    visited.add(neighbor.getLocation());
                    queue.add(neighbor);
                }
            }
        }
        return vein;
    }

    private BlockFace getTargetFace(Player player) {
        float yaw = Math.abs(player.getLocation().getPitch());
        if (yaw > 60) return BlockFace.DOWN;

        float heading = player.getLocation().getYaw() % 360;
        if (heading < 0) heading += 360;
        if (heading < 45 || heading >= 315) return BlockFace.SOUTH;
        if (heading < 135) return BlockFace.WEST;
        if (heading < 225) return BlockFace.NORTH;
        return BlockFace.EAST;
    }

    private void dropOrGive(Player player, ItemStack item, Location loc) {
        if (player.getInventory().firstEmpty() != -1) {
            player.getInventory().addItem(item);
        } else {
            player.getWorld().dropItemNaturally(loc, item);
        }
    }

    private void damageTool(Player player, ItemStack tool, PickaxeType type) {
        if (tool.getItemMeta() != null && tool.getItemMeta().isUnbreakable()) return;
        double chance = 1.0 / type.getDurabilityMultiplier();
        if (Math.random() < chance) {
            if (tool instanceof org.bukkit.inventory.meta.Damageable) {
                org.bukkit.inventory.meta.ItemMeta meta = tool.getItemMeta();
                if (meta instanceof org.bukkit.inventory.meta.Damageable) {
                    org.bukkit.inventory.meta.Damageable dam = (org.bukkit.inventory.meta.Damageable) meta;
                    dam.setDamage(dam.getDamage() + 1);
                    tool.setItemMeta((org.bukkit.inventory.meta.ItemMeta) dam);
                }
            }
        }
    }

    public static Set<Material> getOreMaterials() {
        return Collections.unmodifiableSet(ORE_MATERIALS);
    }
}
