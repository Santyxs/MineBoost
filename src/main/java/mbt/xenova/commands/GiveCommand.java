package mbt.xenova.commands;

import mbt.xenova.MineBoost;
import mbt.xenova.managers.ToolManager;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class GiveCommand {

    public void execute(CommandSender sender, String[] args) {
        MineBoost plugin = MineBoost.getInstance();

        if (plugin.lacksPermission(sender, "mineboost.give")) return;

        if (args.length < 2) {
            sender.sendMessage(plugin.getComponent("command.usage"));
            return;
        }

        ToolManager.ToolFamily family = ToolManager.ToolFamily.fromName(args[0]);
        if (family == null) {
            sender.sendMessage(plugin.getComponent("command.invalid-tool"));
            return;
        }

        ToolManager.ToolTier tier = ToolManager.ToolTier.fromName(args[1]);
        if (tier == null) {
            sender.sendMessage(plugin.getComponent("command.invalid-material"));
            return;
        }

        Player target;
        if (args.length >= 3) {
            target = Bukkit.getPlayer(args[2]);
            if (target == null) {
                sender.sendMessage(plugin.getComponent("command.player-not-found",
                        Map.of("player", args[2])));
                return;
            }
        } else if (sender instanceof Player) {
            target = (Player) sender;
        } else {
            sender.sendMessage(plugin.getComponent("command.console-must-specify-player"));
            return;
        }

        if (!target.hasPermission(tier.getPermission())) {
            sender.sendMessage(plugin.getComponent("command.target-no-permission", Map.of(
                    "player", target.getName(),
                    "tier", tier.getLabel(),
                    "permission", tier.getPermission()
            )));
            return;
        }

        ItemStack item = ToolManager.createTool(family, tier);

        Map<Integer, ItemStack> leftovers = target.getInventory().addItem(item);
        for (ItemStack leftover : leftovers.values()) {
            target.getWorld().dropItemNaturally(target.getLocation(), leftover);
        }

        ItemMeta meta = item.getItemMeta();
        if (meta == null) return;

        String coloredName = LegacyComponentSerializer.legacySection().serialize(Objects.requireNonNull(meta.displayName()));
        String cleanName = PlainTextComponentSerializer.plainText().serialize(Objects.requireNonNull(meta.displayName()));

        target.sendMessage(plugin.getComponent("command.received", Map.of("tool", coloredName)));

        if (!leftovers.isEmpty()) {
            target.sendMessage(plugin.getComponent("command.inventory-full-drop"));
        }

        if (!target.equals(sender)) {
            sender.sendMessage(plugin.getComponent("command.given-to",
                    Map.of("tool", cleanName, "player", target.getName())));
        }
    }

    public List<String> tabComplete(String[] args) {
        List<String> completions = new ArrayList<>();
        if (args.length == 1) {
            completions.addAll(List.of("pickaxe", "shovel", "axe"));
        } else if (args.length == 2) {
            completions.addAll(ToolManager.ToolTier.names());
        } else if (args.length == 3) {
            for (Player p : Bukkit.getOnlinePlayers()) {
                completions.add(p.getName());
            }
        }
        return completions;
    }
}