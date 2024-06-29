package de.noviamc.noviaplotaddons.commands;

import de.noviamc.noviaplotaddons.NoviaPlotAddons;
import de.noviamc.noviaplotaddons.gui.PlotComponentGUI;
import de.noviamc.noviaplotaddons.utils.PlotComponentCategory;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class BorderCommand implements CommandExecutor {

    private final NoviaPlotAddons plugin;

    public BorderCommand(NoviaPlotAddons plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String s, @NotNull String[] args) {
        if(!(sender instanceof Player player)) return true;

        if(!player.hasPermission("noviamc.command.plotaddons.border")) {
            player.sendMessage(this.plugin.getDeveloperAPI().getMessage().getNoPermission());
            return true;
        }

        new PlotComponentGUI(this.plugin, player, "border", PlotComponentCategory.GENERAL, 1);
        return true;
    }
}
