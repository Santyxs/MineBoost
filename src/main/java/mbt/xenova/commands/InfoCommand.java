package mbt.xenova.commands;

import mbt.xenova.MineBoost;
import mbt.xenova.managers.ToolManager;
import org.bukkit.command.CommandSender;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class InfoCommand {

    public void execute(CommandSender sender, String[] args) {
        MineBoost plugin = MineBoost.getInstance();

        if (plugin.lacksPermission(sender, "mineboost.info")) return;

        if (args.length < 1) {
            sender.sendMessage(plugin.getComponent("command.info.usage"));
            return;
        }

        ToolManager.ToolTier tier = ToolManager.ToolTier.fromName(args[0]);
        if (tier == null) {
            sender.sendMessage(plugin.getComponent("command.invalid-material"));
            return;
        }

        int areaSize = plugin.getAreaSize(tier);
        int totalBlocks = areaSize * areaSize;
        int cooldown = plugin.getCooldownSeconds(tier);
        boolean hasPermission = sender.hasPermission(tier.getPermission());

        sender.sendMessage(plugin.getComponent("command.info.header", Map.of("tier", tier.getLabel())));

        sender.sendMessage(plugin.getComponent("command.info.area", Map.of(
                        "size", String.valueOf(areaSize),
                        "blocks", String.valueOf(totalBlocks))));

        sender.sendMessage(plugin.getComponent("command.info.cooldown", Map.of("seconds", String.valueOf(cooldown))));

        sender.sendMessage(plugin.getComponent("command.info.permission", Map.of("permission", tier.getPermission())));

        sender.sendMessage(plugin.getComponent(hasPermission ? "command.info.has-permission" : "command.info.no-permission"));
    }

    public List<String> tabComplete(String[] args) {
        List<String> completions = new ArrayList<>();
        if (args.length == 1) {
            completions.addAll(ToolManager.ToolTier.names());
        }
        return completions;
    }
}