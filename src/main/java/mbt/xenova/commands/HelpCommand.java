package mbt.xenova.commands;

import mbt.xenova.MineBoost;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.CommandSender;

public class HelpCommand {

    private record CommandEntry(String usageKey, String descKey, String permission) {}

    private static final CommandEntry[] ENTRIES = {
            new CommandEntry("command.help.give.usage", "command.help.give.description", "mineboost.give"),
            new CommandEntry("command.help.info.usage", "command.help.info.description", "mineboost.info"),
            new CommandEntry("command.help.reload.usage", "command.help.reload.description", "mineboost.reload"),
            new CommandEntry("command.help.help.usage", "command.help.help.description", "mineboost.help")
    };

    public void execute(CommandSender sender) {
        MineBoost plugin = MineBoost.getInstance();

        if (plugin.lacksPermission(sender, "mineboost.help")) return;

        Component header = plugin.getComponent("command.help.header");
        sender.sendMessage(header);

        for (CommandEntry entry : ENTRIES) {
            if (entry.permission() != null && !sender.hasPermission(entry.permission())) {
                continue;
            }

            Component usageComp = plugin.getComponent(entry.usageKey());
            Component descComp = plugin.getComponent(entry.descKey());

            Component line = Component.text()
                    .append(usageComp)
                    .append(Component.text(" - ", NamedTextColor.GRAY))
                    .append(descComp)
                    .build();

            sender.sendMessage(line);
        }
    }
}