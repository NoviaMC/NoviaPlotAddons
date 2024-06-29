package de.noviamc.noviaplotaddons.models;

import com.plotsquared.core.plot.PlotId;

import javax.annotation.Nullable;

public class PlotRedstoneFilter {

    @Nullable
    private String owner;

    @Nullable
    private PlotId plotId;

    public PlotRedstoneFilter(String input) {
        PlotId plotId = PlotId.fromStringOrNull(input);
        if(plotId != null) {
            this.plotId = plotId;
        } else {
            this.owner = input;
        }
    }

    public @Nullable String getOwner() {
        return owner;
    }

    public @Nullable PlotId getPlotId() {
        return plotId;
    }
}
