package de.noviamc.noviaplotaddons.gui;

import com.plotsquared.core.plot.Plot;
import com.plotsquared.core.plot.flag.implementations.RedstoneFlag;
import de.noviamc.noviadeveloperapi.builder.ItemBuilder;
import de.noviamc.noviadeveloperapi.inventory.ItemPreset;
import de.noviamc.noviadeveloperapi.pagination.PaginatedArrayList;
import de.noviamc.noviadeveloperapi.utils.TimeUtil;
import de.noviamc.noviaplotaddons.NoviaPlotAddons;
import de.noviamc.noviaplotaddons.models.PlotRedstoneFilter;
import de.noviamc.noviaplotaddons.models.RedstonePlot;
import dev.triumphteam.gui.guis.Gui;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class PlotRedstoneGUI extends Gui {

    private final NoviaPlotAddons plugin;

    private final Player player;

    private final Plot plot;

    private final PlotRedstoneFilter filter;

    private final int page;

    public PlotRedstoneGUI(NoviaPlotAddons plugin, Player player, Plot plot, PlotRedstoneFilter filter, int page) {
        super(6, plugin.getDeveloperAPI().getMessage().getPrefix() + "§8Redstone " + (filter != null ? (filter.getOwner() != null ? "(" + filter.getOwner() + ")" : (filter.getPlotId() != null ? "(" + filter.getPlotId().toString() + ")" : "")) : ""), Set.of());
        this.disableAllInteractions();

        this.plugin = plugin;
        this.player = player;
        this.plot = plot;
        this.filter = filter;
        this.page = page;

        this.getFiller().fillBorder(new ItemPreset().fillItem(event -> {}));

        this.build();

        this.open(player);
    }

    private void build() {
        PaginatedArrayList pagination = null;
        if(this.filter == null) {
            pagination = new PaginatedArrayList(this.plugin.getPlotRedstoneService().getRedstonePlots(), 28);
        } else if(this.filter.getOwner() != null) {
            pagination = new PaginatedArrayList(this.plugin.getPlotRedstoneService().getRedstonePlots().stream().filter(redstonePlot ->  redstonePlot.getOwner().equalsIgnoreCase(this.filter.getOwner())).collect(Collectors.toList()), 28);
        } else if(this.filter.getPlotId() != null) {
            pagination = new PaginatedArrayList(this.plugin.getPlotRedstoneService().getRedstonePlots().stream().filter(redstonePlot ->  redstonePlot.getPlotId().toString().equals(this.filter.getPlotId().toString())).collect(Collectors.toList()), 28);
        }

        pagination.getPage(this.page).forEach(rawRedstonePlot -> {
            RedstonePlot redstonePlot = (RedstonePlot) rawRedstonePlot;
            this.addItem(dev.triumphteam.gui.builder.item.ItemBuilder.from(new ItemBuilder(Material.GRASS_BLOCK)
                    .displayName(redstonePlot.getPlotId().toString())
                    .lore("§7", "§7Plot-Besitzer§8: §b" + redstonePlot.getOwner(), "§7", "§7Hinzugefügt§8:", "§8 §8 §8 • §7von§8: §b" + redstonePlot.getActivatedBy(), "§8 §8 §8 • §7am§8: §b" + TimeUtil.getFormattedDate(redstonePlot.getActivatedAt(), "dd.MM.yyyy 'um' HH:mm 'Uhr'"), "§7", "§8» §7Klicke zum Teleportieren")
                    .toItemStack()).asGuiItem(event -> {
                        this.player.chat("/p v " + redstonePlot.getPlotId().toString());
            }));
        });

        if(this.plot != null) {
            if(this.plot.hasOwner()) {
                if(this.plot.getFlag(RedstoneFlag.class)) {
                    this.setItem(49, dev.triumphteam.gui.builder.item.ItemBuilder.from(new ItemBuilder(Material.REDSTONE)
                            .displayName("§7Redstone§8: §cDeaktivieren")
                            .glint(true)
                            .toItemStack()).asGuiItem(event -> {
                        this.plugin.getPlotRedstoneService().removeRedstonePlot(this.plot.getId());
                        this.player.sendMessage("§9§lPLOT §8➜ §7Du hast erfolgreich Redstone auf dem Plot §b" + this.plot.getId().toString() + " §7deaktiviert.");
                        this.plot.setFlag(RedstoneFlag.class, "false");
                        this.player.closeInventory();
                    }));
                } else {
                    this.setItem(49, dev.triumphteam.gui.builder.item.ItemBuilder.from(new ItemBuilder(Material.REDSTONE)
                            .displayName("§7Redstone§8: §cAktivieren")
                            .glint(true)
                            .toItemStack()).asGuiItem(event -> {
                        this.plugin.getPlotRedstoneService().addRedstonePlot(new RedstonePlot(this.plot.getId(), this.plugin.getDeveloperAPI().getUser().getUserInfo(this.plot.getOwner()).getName(), this.player.getName(), System.currentTimeMillis()));
                        this.player.sendMessage("§9§lPLOT §8➜ §7Du hast erfolgreich Redstone auf dem Plot §b" + this.plot.getId().toString() + " §7aktiviert.");
                        this.plot.setFlag(RedstoneFlag.class, "true");
                        this.player.closeInventory();
                    }));
                }
            }
        }

        if(pagination.hasPreviousPage()) {
            this.setItem(48, new ItemPreset().previousPageAction(event -> new PlotRedstoneGUI(this.plugin, this.player, this.plot, this.filter, this.page - 1), this.page));
        }
        if(pagination.hasNextPage()) {
            this.setItem(50, new ItemPreset().nextPageAction(event -> new PlotRedstoneGUI(this.plugin, this.player, this.plot, this.filter, this.page + 1), this.page));
        }
    }
}
