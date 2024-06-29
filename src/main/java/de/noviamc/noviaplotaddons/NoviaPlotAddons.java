package de.noviamc.noviaplotaddons;

import com.plotsquared.core.PlotSquared;
import de.noviamc.noviadeveloperapi.NoviaDeveloperAPI;
import de.noviamc.noviadeveloperapi.database.DatabaseConfig;
import de.noviamc.noviadeveloperapi.database.DatabaseProvider;
import de.noviamc.noviaplotaddons.commands.BorderCommand;
import de.noviamc.noviaplotaddons.commands.PlotAddonsCommand;
import de.noviamc.noviaplotaddons.commands.WallCommand;
import de.noviamc.noviaplotaddons.listeners.PlayerCommandPreprocessListener;
import de.noviamc.noviaplotaddons.listeners.PlayerJoinListener;
import de.noviamc.noviaplotaddons.listeners.PostPlotChangeOwnerListener;
import de.noviamc.noviaplotaddons.listeners.PlotDeleteListener;
import de.noviamc.noviaplotaddons.services.PlotComponentService;
import de.noviamc.noviaplotaddons.services.PlotRedstoneService;
import org.bukkit.plugin.java.JavaPlugin;

import java.sql.Connection;
import java.sql.SQLException;

public final class NoviaPlotAddons extends JavaPlugin {

    private DatabaseProvider databaseProvider;

    private PlotComponentService plotComponentService;
    private PlotRedstoneService plotRedstoneService;

    @Override
    public void onEnable() {
        this.databaseProvider = new DatabaseProvider(new DatabaseConfig("plotAddons"));
        try(Connection connection = this.databaseProvider.getDataSource().getConnection()) {
            connection.prepareStatement("CREATE TABLE IF NOT EXISTS redstone_plots (plotId VARCHAR(128) PRIMARY KEY, plotOwner VARCHAR(128), activatedBy VARCHAR(128), activatedAt VARCHAR(128))").executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        this.plotComponentService = new PlotComponentService(this);
        this.plotComponentService.loadComponentTypes();
        this.plotRedstoneService = new PlotRedstoneService(this);
        this.plotRedstoneService.load();

        this.init();
    }

    private void init() {
        this.getCommand("border").setExecutor(new BorderCommand(this));
        this.getCommand("plotaddons").setExecutor(new PlotAddonsCommand(this));
        this.getCommand("wall").setExecutor(new WallCommand(this));

        this.getServer().getPluginManager().registerEvents(new PlayerCommandPreprocessListener(this), this);
        this.getServer().getPluginManager().registerEvents(new PlayerJoinListener(this), this);
        PlotSquared.get().getEventDispatcher().registerListener(new PlotDeleteListener(this));
        PlotSquared.get().getEventDispatcher().registerListener(new PostPlotChangeOwnerListener(this));
    }

    @Override
    public void onDisable() {
        this.plotComponentService.saveComponentTypes();

        this.databaseProvider.disconnect();
    }

    public PlotRedstoneService getPlotRedstoneService() {
        return plotRedstoneService;
    }

    public PlotComponentService getPlotComponentService() {
        return plotComponentService;
    }

    public DatabaseProvider getDatabaseProvider() {
        return databaseProvider;
    }

    public NoviaDeveloperAPI getDeveloperAPI() {
        return NoviaDeveloperAPI.getInstance();
    }
}
