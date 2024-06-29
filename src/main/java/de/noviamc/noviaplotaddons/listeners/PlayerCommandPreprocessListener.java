package de.noviamc.noviaplotaddons.listeners;

import com.plotsquared.core.player.PlotPlayer;
import com.plotsquared.core.plot.Plot;
import de.noviamc.noviaplotaddons.NoviaPlotAddons;
import de.noviamc.noviaplotaddons.gui.PlotRedstoneGUI;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;

public class PlayerCommandPreprocessListener implements Listener {

    private final NoviaPlotAddons plugin;

    public PlayerCommandPreprocessListener(NoviaPlotAddons plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerCommandPreprocess(PlayerCommandPreprocessEvent event) {
        Player player = event.getPlayer();
        if(event.getMessage().equalsIgnoreCase("/p redstone") || event.getMessage().equalsIgnoreCase("/plot redstone")) {
            event.setCancelled(true);
            if(!player.hasPermission("noviamc.command.plot.redstone")) {
                player.sendMessage(this.plugin.getDeveloperAPI().getMessage().getNoPermission());
                return;
            }

            new PlotRedstoneGUI(this.plugin, player, PlotPlayer.from(player).getCurrentPlot(), null, 1);
        }
    }
}
