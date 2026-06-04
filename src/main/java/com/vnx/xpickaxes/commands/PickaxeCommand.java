package com.vnx.xpickaxes.commands;

import com.vnx.xpickaxes.XPickaxes;
import com.vnx.xpickaxes.gui.PickaxeConfigGui;
import com.vnx.xpickaxes.models.PickaxeType;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.*;
import java.util.stream.Collectors;


public class PickaxeCommand implements CommandExecutor, TabCompleter {

    private final XPickaxes plugin;

    public PickaxeCommand(XPickaxes plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sendHelp(sender, label);
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "give"   -> handleGive(sender, args);
            case "list"   -> handleList(sender);
            case "menu"   -> handleMenu(sender);
            case "reload" -> handleReload(sender);
            case "help"   -> sendHelp(sender, label);
            default       -> sender.sendMessage(plugin.getConfigManager().getMessage("unknown-command"));
        }
        return true;
    }


    private void handleGive(CommandSender sender, String[] args) {
        if (!sender.hasPermission("xpickaxes.give")) {
            sender.sendMessage(plugin.getConfigManager().getMessage("no-permission"));
            return;
        }

        if (args.length < 2) {
            sender.sendMessage(plugin.getConfigManager().getPrefix() + "§cUsage: /xpickaxe give <type> [player]");
            return;
        }

        String typeId = args[1].toLowerCase();
        PickaxeType type = plugin.getPickaxeManager().getPickaxe(typeId);
        if (type == null) {
            sender.sendMessage(plugin.getConfigManager().getMessage("invalid-pickaxe", "{type}", typeId));
            return;
        }

        Player target;
        if (args.length >= 3) {
            target = Bukkit.getPlayer(args[2]);
            if (target == null) {
                sender.sendMessage(plugin.getConfigManager().getMessage("player-not-found", "{player}", args[2]));
                return;
            }
        } else {
            if (!(sender instanceof Player)) {
                sender.sendMessage(plugin.getConfigManager().getMessage("player-only"));
                return;
            }
            target = (Player) sender;
        }

        ItemStack item = plugin.getPickaxeManager().buildItem(type);
        Map<Integer, ItemStack> leftover = target.getInventory().addItem(item);
        if (!leftover.isEmpty()) {
            leftover.values().forEach(i -> target.getWorld().dropItemNaturally(target.getLocation(), i));
            target.sendMessage(plugin.getConfigManager().getMessage("inventory-full"));
        }

        target.sendMessage(plugin.getConfigManager().getMessage("pickaxe-given", "{name}", type.getDisplayName()));
        if (!sender.equals(target)) {
            sender.sendMessage(plugin.getConfigManager().getMessage("pickaxe-given-other",
                    "{name}", type.getDisplayName(), "{player}", target.getName()));
        }
    }

    private void handleList(CommandSender sender) {
        sender.sendMessage(plugin.getConfigManager().getPrefix() + "§eAvailable pickaxe types:");
        for (PickaxeType type : plugin.getPickaxeManager().getPickaxes().values()) {
            sender.sendMessage("  §8▸ §b" + type.getId() + " §7— " + type.getDisplayName()
                    + " §8(§e" + type.getAreaSize() + "x" + type.getAreaSize() + "§8)");
        }
    }

    private void handleMenu(CommandSender sender) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(plugin.getConfigManager().getMessage("player-only"));
            return;
        }

        if (!player.hasPermission("xpickaxes.menu")) {
            player.sendMessage(plugin.getConfigManager().getMessage("no-permission"));
            return;
        }

        ItemStack item = player.getInventory().getItemInMainHand();
        PickaxeType type = plugin.getPickaxeManager().getPickaxeType(item);
        if (type == null) {
            player.sendMessage(plugin.getConfigManager().getPrefix() + "§cHold a custom pickaxe to open the menu.");
            return;
        }

        new PickaxeConfigGui(plugin, player, type, item).open();
    }

    private void handleReload(CommandSender sender) {
        if (!sender.hasPermission("xpickaxes.reload")) {
            sender.sendMessage(plugin.getConfigManager().getMessage("no-permission"));
            return;
        }
        plugin.reload();
        sender.sendMessage(plugin.getConfigManager().getMessage("plugin-reloaded"));
    }

    private void sendHelp(CommandSender sender, String label) {
        String p = plugin.getConfigManager().getPrefix();
        sender.sendMessage(p + "§b§lxPickaxes §7v" + plugin.getDescription().getVersion() + " §8— Help");
        sender.sendMessage("§8▸ §e/" + label + " give <type> [player] §7— Give a custom pickaxe");
        sender.sendMessage("§8▸ §e/" + label + " list §7— List all pickaxe types");
        sender.sendMessage("§8▸ §e/" + label + " menu §7— Open config menu for held pickaxe §8(requires §7xpickaxes.menu§8)");
        sender.sendMessage("§8▸ §e/" + label + " reload §7— Reload plugin config");
        sender.sendMessage("§8▸ §7Also: §eRight-click §7while holding a custom pickaxe.");
    }


    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            List<String> subs = new ArrayList<>(Arrays.asList("give", "list", "menu", "reload", "help"));
            return filter(subs, args[0]);
        }

        if (args.length == 2 && args[0].equalsIgnoreCase("give")) {
            List<String> types = new ArrayList<>(plugin.getPickaxeManager().getPickaxes().keySet());
            return filter(types, args[1]);
        }

        if (args.length == 3 && args[0].equalsIgnoreCase("give") && sender.hasPermission("xpickaxes.give")) {
            return Bukkit.getOnlinePlayers().stream()
                    .map(Player::getName)
                    .filter(n -> n.toLowerCase().startsWith(args[2].toLowerCase()))
                    .collect(Collectors.toList());
        }

        return Collections.emptyList();
    }

    private List<String> filter(List<String> options, String prefix) {
        return options.stream()
                .filter(s -> s.toLowerCase().startsWith(prefix.toLowerCase()))
                .collect(Collectors.toList());
    }
}
