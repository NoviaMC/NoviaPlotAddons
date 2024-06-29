package de.noviamc.noviaplotaddons.services;

import com.plotsquared.core.configuration.ConfigurationUtil;
import com.plotsquared.core.player.PlotPlayer;
import com.plotsquared.core.plot.Plot;
import com.sk89q.worldedit.function.pattern.Pattern;
import de.noviamc.noviaplotaddons.NoviaPlotAddons;
import de.noviamc.noviaplotaddons.models.PlotComponentType;
import de.noviamc.noviaplotaddons.utils.PlotComponentCategory;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class PlotComponentService {

    private final NoviaPlotAddons plugin;

    private final Map<PlotComponentCategory, List<PlotComponentType>> componentTypes;

    private final File file;

    private final FileConfiguration configuration;

    public PlotComponentService(NoviaPlotAddons plugin) {
        this.plugin = plugin;
        this.componentTypes = new HashMap<>();

        this.file = new File("/home/storage/" + this.plugin.getServer().getPort() + "/plotaddons", "plotComponents.yml");
        if(this.file.exists()) {
            boolean ignored = this.file.mkdirs();
        }
        if(this.file.exists()) {
            try {
                boolean ignored = this.file.createNewFile();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        this.configuration = YamlConfiguration.loadConfiguration(this.file);

        this.loadDefaults();
    }

    private void loadDefaults() {
        for(PlotComponentCategory category : PlotComponentCategory.values()) {
            ConfigurationSection section = this.configuration.getConfigurationSection(category.getName());
            if(section == null) {
                this.configuration.set(category.getName() + "." + Material.DIRT.name(), -1L);
            }
        }
        this.saveConfiguration();
    }

    public void loadComponentTypes() {
        for(PlotComponentCategory category : PlotComponentCategory.values()) {
            ConfigurationSection section = this.configuration.getConfigurationSection(category.getName());
            if(section != null) {
                List<PlotComponentType> componentTypes = new ArrayList<>();
                for(String key : section.getKeys(false)) {
                    componentTypes.add(new PlotComponentType(Material.getMaterial(key), section.getLong(key)));
                }
                this.componentTypes.put(category, componentTypes);
            }
        }
    }

    public void saveComponentTypes() {
        for(Map.Entry<PlotComponentCategory, List<PlotComponentType>> map : this.componentTypes.entrySet()) {
            this.configuration.set(map.getKey().getName(), null);
            for(PlotComponentType componentType : map.getValue()) {
                this.configuration.set(map.getKey().getName() + "." + componentType.getMaterial().name(), componentType.getPrice());
            }
        }
        this.saveConfiguration();
    }

    private void saveConfiguration() {
        try {
            this.configuration.save(this.file);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void addComponentType(PlotComponentCategory category, Material material, long price) {
        this.componentTypes.get(category).add(new PlotComponentType(material, price));
        this.saveComponentTypes();
    }

    public void removeComponentType(PlotComponentCategory category, Material material) {
        for(PlotComponentType componentType : this.componentTypes.get(category)) {
            if(componentType.getMaterial() == material) {
                this.componentTypes.get(category).remove(componentType);
                this.saveComponentTypes();
                break;
            }
        }
    }

    public PlotComponentType getComponentType(PlotComponentCategory category, Material material) {
        for(PlotComponentType componentType : this.componentTypes.get(category)) {
            if(componentType.getMaterial() == material) {
                return componentType;
            }
        }
        return null;
    }

    public void setPlotComponent(Player player, Plot plot, String type, Material material) {
        Pattern pattern = ConfigurationUtil.BLOCK_BUCKET.parseString(material.name()).toPattern();
        for(Plot connectedPlot : plot.getConnectedPlots()) {
            connectedPlot.getPlotModificationManager().setComponent(type, pattern, PlotPlayer.from(player), null);
        }
    }

    public Map<PlotComponentCategory, List<PlotComponentType>> getComponentTypes() {
        return componentTypes;
    }
}
