package de.noviamc.noviaplotaddons.services;

import com.plotsquared.core.PlotSquared;
import com.plotsquared.core.plot.Plot;
import com.plotsquared.core.plot.PlotId;
import com.plotsquared.core.plot.flag.implementations.RedstoneFlag;
import de.noviamc.noviaplotaddons.NoviaPlotAddons;
import de.noviamc.noviaplotaddons.models.RedstonePlot;
import org.bukkit.Bukkit;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;

public class PlotRedstoneService {

    private final NoviaPlotAddons plugin;

    private final List<RedstonePlot> redstonePlots;

    public PlotRedstoneService(NoviaPlotAddons plugin) {
        this.plugin = plugin;
        this.redstonePlots = new ArrayList<>();
    }

    public void load() {
        try(Connection connection = this.plugin.getDatabaseProvider().getDataSource().getConnection(); ResultSet resultSet = connection.prepareStatement("SELECT * FROM redstone_plots").executeQuery()) {
            while(resultSet.next()) {
                PlotId plotId = PlotId.fromString(resultSet.getString("plotId"));
                this.redstonePlots.add(new RedstonePlot(PlotId.fromString(resultSet.getString("plotId")), resultSet.getString("plotOwner"), resultSet.getString("activatedBy"), resultSet.getLong("activatedAt")));
                if(!PlotSquared.get().getPlotAreaManager().getPlotArea("Plots", null).getPlot(plotId).getFlag(RedstoneFlag.class)) {
                    this.plugin.getLogger().log(Level.WARNING, plotId.toString() + " haven't set \"redstone = true\". The plot will be remove from the list.");
                    this.removeRedstonePlot(plotId);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void importPlots() {
        List<Plot> addedPlots = new ArrayList<>();
        for(Plot plot : PlotSquared.get().getPlotAreaManager().getPlotArea("Plots", null).getPlots()) {
            for(Plot plot1 : plot.getConnectedPlots()) {
                if(plot1 != plot) {
                    addedPlots.add(plot1);
                }
            }
            if(!addedPlots.contains(plot)) {
                if(plot.getFlag(RedstoneFlag.class)) {
                    if(!this.isRedstonePlot(plot.getId())) {
                        this.addRedstonePlot(new RedstonePlot(plot.getId(), Bukkit.getOfflinePlayer(plot.getOwner()).getName(), "DevOrange", System.currentTimeMillis()));
                    }
                }
            }
        }
    }

    public void addRedstonePlot(RedstonePlot redstonePlot) {
        this.redstonePlots.add(redstonePlot);
        try(Connection connection = this.plugin.getDatabaseProvider().getDataSource().getConnection()) {
            connection.prepareStatement("INSERT INTO redstone_plots VALUES('" + redstonePlot.getPlotId().toString() + "','" + redstonePlot.getOwner() + "','" + redstonePlot.getActivatedBy() + "','" + redstonePlot.getActivatedAt() + "')").executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void removeRedstonePlot(PlotId plotId) {
        this.redstonePlots.removeIf(redstonePlot -> redstonePlot.getPlotId().toString().equals(plotId.toString()));
        try(Connection connection = this.plugin.getDatabaseProvider().getDataSource().getConnection()) {
            connection.prepareStatement("DELETE FROM redstone_plots WHERE plotId = '" + plotId.toString() + "'").executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public boolean isRedstonePlot(PlotId plotId) {
        for(RedstonePlot redstonePlot : this.redstonePlots) {
            if(redstonePlot.getPlotId().toString().equals(plotId.toString())) {
                return true;
            }
        }
        return false;
    }

    public RedstonePlot getRedstonePlot(PlotId plotId) {
        for(RedstonePlot redstonePlot : this.redstonePlots) {
            if(redstonePlot.getPlotId().toString().equals(plotId.toString())) {
                return redstonePlot;
            }
        }
        return null;
    }

    public List<RedstonePlot> getRedstonePlots() {
        return redstonePlots;
    }
}
