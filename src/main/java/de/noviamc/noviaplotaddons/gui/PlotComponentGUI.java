package de.noviamc.noviaplotaddons.gui;

import com.plotsquared.core.player.PlotPlayer;
import com.plotsquared.core.plot.Plot;
import de.noviamc.noviadeveloperapi.builder.ItemBuilder;
import de.noviamc.noviadeveloperapi.inventory.ItemPreset;
import de.noviamc.noviadeveloperapi.pagination.PaginatedArrayList;
import de.noviamc.noviadeveloperapi.utils.StringUtil;
import de.noviamc.noviaplotaddons.NoviaPlotAddons;
import de.noviamc.noviaplotaddons.models.PlotComponentType;
import de.noviamc.noviaplotaddons.utils.PlotComponentCategory;
import dev.triumphteam.gui.guis.Gui;
import net.luckperms.api.node.types.PermissionNode;
import net.milkbowl.vault.economy.EconomyResponse;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class PlotComponentGUI extends Gui {

    private final NoviaPlotAddons plugin;

    private final Player player;

    private final String type;

    private final PlotComponentCategory category;

    private final int page;

    public PlotComponentGUI(NoviaPlotAddons plugin, Player player, String type, PlotComponentCategory category, int page) {
        super(6, plugin.getDeveloperAPI().getMessage().getPrefix() + (type.equals("border") ? "§8Ränder" : "§8Wände"), Set.of());
        this.disableAllInteractions();

        this.plugin = plugin;
        this.player = player;
        this.type = type;
        this.category = category;
        this.page = page;

        this.getFiller().fillBorder(new ItemPreset().fillItem(event -> {}));
        this.getFiller().fillBetweenPoints(2, 2, 2, 8, new ItemPreset().fillItem(event -> {}));

        this.build();

        this.open(player);
    }

    private void build() {
        for(PlotComponentCategory possibleCategory : PlotComponentCategory.values()) {
            if(possibleCategory == this.category) {
                this.setItem(possibleCategory.getSlot(), dev.triumphteam.gui.builder.item.ItemBuilder.from(new ItemBuilder(possibleCategory.getPreview())
                        .displayName(possibleCategory.getDisplayName())
                        .glint(true)
                        .toItemStack()).asGuiItem());
            } else {
                this.setItem(possibleCategory.getSlot(), dev.triumphteam.gui.builder.item.ItemBuilder.from(new ItemBuilder(possibleCategory.getPreview())
                        .displayName(possibleCategory.getDisplayName())
                        .toItemStack()).asGuiItem(event -> {
                            new PlotComponentGUI(this.plugin, this.player, this.type, possibleCategory, 1);
                }));
            }
        }

        this.setItem(6, 5, dev.triumphteam.gui.builder.item.ItemBuilder.from(new ItemBuilder(Material.BARRIER)
                .displayName("§c§lZurücksetzen")
                .toItemStack()).asGuiItem(event -> {
                    Plot plot = PlotPlayer.from(this.player).getCurrentPlot();
                    if(plot == null) {
                        this.player.sendMessage(this.plugin.getDeveloperAPI().getMessage().getPrefix() + "§7Du befindest dich nicht auf einem Plot.");
                        return;
                    }
                    if(!plot.getOwners().contains(this.player.getUniqueId()) && !this.player.hasPermission("noviamc.command.plotaddons.admin")) {
                        this.player.sendMessage(this.plugin.getDeveloperAPI().getMessage().getPrefix() + "§7Du kannst dieses Plot nicht modifizieren.");
                        return;
                    }

                    String var1 = this.type.equals("border") ? "den Plot-Rand" : "die Plot-Wand";
                    this.player.sendMessage(this.plugin.getDeveloperAPI().getMessage().getPrefix() + "§7Du hast §b" + var1 + " §7erfolgreich zurückgesetzt.");
                    this.plugin.getPlotComponentService().setPlotComponent(this.player, plot, this.type, this.type.equals("border") ? Material.DEEPSLATE_BRICKS : Material.COBBLED_DEEPSLATE);
                    this.player.closeInventory();
        }));

        PaginatedArrayList pagination = new PaginatedArrayList(this.plugin.getPlotComponentService().getComponentTypes().get(this.category), 21);
        pagination.getPage(this.page).reversed().forEach(component -> {
            PlotComponentType componentType = (PlotComponentType) component;
            boolean permitted = this.player.hasPermission("noviamc.command.plotaddons." + this.type + "." + componentType.getMaterial().name().toLowerCase());

            List<String> lore = new ArrayList<>();
            if(componentType.getPrice() == -1L) {
                lore.add("§7");
                lore.add("§7Freigeschaltet§8: " + (permitted ? "§aJa" : "§cNein"));
                lore.add("§7");
                lore.add("§8(§c§lSPEZIAL§8)");
            } else if(permitted) {
                lore.add("§7");
                lore.add("§7Freigeschaltet§8: §aJa");
                lore.add("§7");
                lore.add("§8» §7Klicke zum Aktivieren");
            } else {
                lore.add("§7");
                lore.add("§7Freigeschaltet§8: §cNein");
                lore.add("§7Preis§8: §b" + StringUtil.moneyFormat(componentType.getPrice()) + "$");
                lore.add("§7");
                lore.add("§8» §7Klicke zum Kaufen");
            }

            this.addItem(dev.triumphteam.gui.builder.item.ItemBuilder.from(new ItemBuilder(componentType.getMaterial())
                    .lore(lore)
                    .toItemStack()).asGuiItem(event -> {
                        if(permitted) {
                            Plot plot = PlotPlayer.from(this.player).getCurrentPlot();
                            if(plot == null) {
                                this.player.sendMessage(this.plugin.getDeveloperAPI().getMessage().getPrefix() + "§7Du befindest dich nicht auf einem Plot.");
                                return;
                            }
                            if(!plot.getOwners().contains(this.player.getUniqueId()) && !this.player.hasPermission("noviamc.command.plotaddons.admin")) {
                                this.player.sendMessage(this.plugin.getDeveloperAPI().getMessage().getPrefix() + "§7Du kannst dieses Plot nicht modifizieren.");
                                return;
                            }

                            String var1 = this.type.equals("border") ? "den Plot-Rand" : "die Plot-Wand";
                            this.player.sendMessage(this.plugin.getDeveloperAPI().getMessage().getPrefix() + "§7Du hast §b" + var1 + " §7erfolgreich zu §b" + componentType.getMaterial().name() + " §7geändert.");
                            this.plugin.getPlotComponentService().setPlotComponent(this.player, plot, this.type, componentType.getMaterial());
                            this.player.closeInventory();
                        } else if(componentType.getPrice() >= 0) {
                            EconomyResponse economyResponse = this.plugin.getDeveloperAPI().getEconomy().withdrawPlayer(this.player, componentType.getPrice());
                            if(economyResponse.type == EconomyResponse.ResponseType.SUCCESS) {
                                this.plugin.getDeveloperAPI().getLuckPerms().getUserManager().modifyUser(this.player.getUniqueId(), user -> {
                                    user.data().add(PermissionNode.builder("noviamc.command.plotaddons." + this.type + "." + componentType.getMaterial().name().toLowerCase()).value(true).build());
                                });
                                this.player.sendMessage(this.plugin.getDeveloperAPI().getMessage().getPrefix() + "§7Du hast dir die Plot-Anpassung §8(§b" + componentType.getMaterial().name() + "§8) §7erfolgreich für §b" + StringUtil.moneyFormat(componentType.getPrice()) + "$ §7gekauft.");
                            } else {
                                this.player.sendMessage(this.plugin.getDeveloperAPI().getMessage().getPrefix() + "§7Du besitzt nicht genug Geld.");
                            }
                            this.player.closeInventory();
                        }
            }));

            if(pagination.hasPreviousPage()) {
                this.setItem(48, new ItemPreset().previousPageAction(event -> new PlotComponentGUI(this.plugin, this.player, this.type, this.category, this.page - 1), this.page));
            }
            if(pagination.hasNextPage()) {
                this.setItem(50, new ItemPreset().nextPageAction(event -> new PlotComponentGUI(this.plugin, this.player, this.type, this.category, this.page + 1), this.page));
            }
        });

    }
}
