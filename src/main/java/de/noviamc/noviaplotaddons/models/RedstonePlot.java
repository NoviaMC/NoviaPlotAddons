package de.noviamc.noviaplotaddons.models;

import com.plotsquared.core.plot.PlotId;

public class RedstonePlot {

    private final PlotId plotId;

    private final String owner;

    private final String activatedBy;

    private final long activatedAt;

    public RedstonePlot(PlotId plotId, String owner, String activatedBy, long activatedAt) {
        this.plotId = plotId;
        this.owner = owner;
        this.activatedBy = activatedBy;
        this.activatedAt = activatedAt;
    }

    public PlotId getPlotId() {
        return plotId;
    }

    public String getOwner() {
        return owner;
    }

    public String getActivatedBy() {
        return activatedBy;
    }

    public long getActivatedAt() {
        return activatedAt;
    }
}
