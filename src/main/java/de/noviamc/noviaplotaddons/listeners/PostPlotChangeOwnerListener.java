package de.noviamc.noviaplotaddons.listeners;

import com.google.common.eventbus.Subscribe;
import com.plotsquared.core.events.post.PostPlotChangeOwnerEvent;
import com.plotsquared.core.plot.Plot;
import com.plotsquared.core.plot.flag.implementations.RedstoneFlag;
import de.noviamc.noviaplotaddons.NoviaPlotAddons;
import de.noviamc.noviaplotaddons.models.RedstonePlot;

public class PostPlotChangeOwnerListener {

    private final NoviaPlotAddons plugin;

    public PostPlotChangeOwnerListener(NoviaPlotAddons plugin) {
        this.plugin = plugin;
    }

    @Subscribe
    public void onPostPlotChangeOwner(PostPlotChangeOwnerEvent event) {
        if(event.hasOldOwner()) {
            Plot plot = event.getPlot();
            RedstonePlot redstonePlot = this.plugin.getPlotRedstoneService().getRedstonePlot(plot.getId());
            if(redstonePlot != null) {
                this.plugin.getPlotRedstoneService().removeRedstonePlot(plot.getId());
                this.plugin.getPlotRedstoneService().addRedstonePlot(new RedstonePlot(plot.getId(), this.plugin.getDeveloperAPI().getUser().getUserInfo(plot.getOwner()).getName(), redstonePlot.getActivatedBy(), System.currentTimeMillis()));
            } else {
                if(plot.getFlag(RedstoneFlag.class)) {
                    this.plugin.getPlotRedstoneService().addRedstonePlot(new RedstonePlot(plot.getId(), this.plugin.getDeveloperAPI().getUser().getUserInfo(plot.getOwner()).getName(), event.getPlotPlayer().getName(), System.currentTimeMillis()));
                }
            }
        }
    }
}
