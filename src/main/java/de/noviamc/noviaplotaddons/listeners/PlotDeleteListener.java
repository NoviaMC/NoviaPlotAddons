package de.noviamc.noviaplotaddons.listeners;

import com.google.common.eventbus.Subscribe;
import com.plotsquared.core.events.PlotDeleteEvent;
import de.noviamc.noviaplotaddons.NoviaPlotAddons;

public class PlotDeleteListener {

    private final NoviaPlotAddons plugin;

    public PlotDeleteListener(NoviaPlotAddons plugin) {
        this.plugin = plugin;
    }

    @Subscribe
    public void onPlotDelete(PlotDeleteEvent event) {
        this.plugin.getPlotRedstoneService().removeRedstonePlot(event.getPlotId());
    }
}
