package de.noviamc.noviaplotaddons.commands;

import com.plotsquared.core.player.PlotPlayer;
import de.noviamc.noviadeveloperapi.utils.ComparisonUtil;
import de.noviamc.noviadeveloperapi.utils.StringUtil;
import de.noviamc.noviaplotaddons.NoviaPlotAddons;
import de.noviamc.noviaplotaddons.gui.PlotRedstoneGUI;
import de.noviamc.noviaplotaddons.models.PlotComponentType;
import de.noviamc.noviaplotaddons.models.PlotRedstoneFilter;
import de.noviamc.noviaplotaddons.models.RedstonePlot;
import de.noviamc.noviaplotaddons.utils.PlotComponentCategory;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class PlotAddonsCommand implements CommandExecutor, TabExecutor {

    private final NoviaPlotAddons plugin;

    public PlotAddonsCommand(NoviaPlotAddons plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String s, @NotNull String[] args) {
        if(!(sender instanceof Player player)) return true;

        if(!player.hasPermission("noviamc.command.plotaddons")) {
            player.sendMessage(this.plugin.getDeveloperAPI().getMessage().getNoPermission());
            return true;
        }

        if(args.length == 1) {
            if(args[0].equalsIgnoreCase("redstone")) {
                if(!player.hasPermission("noviamc.command.plotaddons.redstone")) {
                    player.sendMessage(this.plugin.getDeveloperAPI().getMessage().getNoPermission());
                    return true;
                }

                new PlotRedstoneGUI(this.plugin, player, PlotPlayer.from(player).getCurrentPlot(), null, 1);
                return true;
            }
        }
        if(args.length == 2) {
            if(args[0].equalsIgnoreCase("redstone")) {
                if(!player.hasPermission("noviamc.command.plotaddons.redstone")) {
                    player.sendMessage(this.plugin.getDeveloperAPI().getMessage().getNoPermission());
                    return true;
                }

                new PlotRedstoneGUI(this.plugin, player, PlotPlayer.from(player).getCurrentPlot(), new PlotRedstoneFilter(args[1]), 1);
                return true;
            }
        }
        if(args.length == 4) {
            if(args[0].equalsIgnoreCase("components")) {
                PlotComponentCategory componentCategory = PlotComponentCategory.of(args[1]);
                if(componentCategory == null) {
                    player.sendMessage(this.plugin.getDeveloperAPI().getMessage().getPrefix() + "§7Die Kategorie §b" + args[1] + " §7existiert nicht.");
                    return true;
                }

                if(args[2].equalsIgnoreCase("remove")) {
                    if(!player.hasPermission("noviamc.command.plotaddons.components.remove")) {
                        player.sendMessage(this.plugin.getDeveloperAPI().getMessage().getNoPermission());
                        return true;
                    }

                    Material material = Material.getMaterial(args[3].toUpperCase());
                    if(material == null) {
                        List<Material> possibleMaterials = new ArrayList<>();
                        this.plugin.getPlotComponentService().getComponentTypes().get(componentCategory).forEach(componentType -> possibleMaterials.add(componentType.getMaterial()));
                        player.sendMessage(this.plugin.getDeveloperAPI().getMessage().getPrefix() + "§7Das Material §b" + args[3] + " §7existiert nicht.");
                        player.sendMessage(this.plugin.getDeveloperAPI().getMessage().getPrefix() + "§7Meinst du§8: §b" + new ComparisonUtil<>(args[3].toUpperCase(), possibleMaterials, Material::name).getBestMatch().toLowerCase());
                        return true;
                    }
                    if(this.plugin.getPlotComponentService().getComponentType(componentCategory, material) == null) {
                        player.sendMessage(this.plugin.getDeveloperAPI().getMessage().getPrefix() + "§7Das Material §b" + material.name().toLowerCase() + " §7ist nicht in der Kategorie " + componentCategory.getDisplayName() + "§7.");
                        return true;
                    }

                    player.sendMessage(this.plugin.getDeveloperAPI().getMessage().getPrefix() + "§7Das Material §b" + material.name().toLowerCase() + " §7wurde aus Kategorie " + componentCategory.getDisplayName() + " §7entfernt.");
                    this.plugin.getPlotComponentService().removeComponentType(componentCategory, material);
                    return true;
                }
            }
        }
        if(args.length == 5) {
            if(args[0].equalsIgnoreCase("components")) {
                PlotComponentCategory componentCategory = PlotComponentCategory.of(args[1]);
                if(componentCategory == null) {
                    player.sendMessage(this.plugin.getDeveloperAPI().getMessage().getPrefix() + "§7Die Kategorie §b" + args[1] + " §7existiert nicht.");
                    return true;
                }

                if(args[2].equals("add")) {
                    if(!player.hasPermission("noviamc.command.plotaddons.components.add")) {
                        player.sendMessage(this.plugin.getDeveloperAPI().getMessage().getNoPermission());
                        return true;
                    }

                    Material material = Material.getMaterial(args[3].toUpperCase());
                    if(material == null) {
                        player.sendMessage(this.plugin.getDeveloperAPI().getMessage().getPrefix() + "§7Das Material §b" + args[3] + " §7existiert nicht.");
                        player.sendMessage(this.plugin.getDeveloperAPI().getMessage().getPrefix() + "§7Meinst du§8: §b" + new ComparisonUtil<>(args[3].toUpperCase(), Material.values(), Material::name).getBestMatch().toLowerCase());
                        return true;
                    }
                    if(this.plugin.getPlotComponentService().getComponentType(componentCategory, material) != null) {
                        player.sendMessage(this.plugin.getDeveloperAPI().getMessage().getPrefix() + "§7Das Material §b" + material.name().toLowerCase() + " §7ist bereits in der Kategorie " + componentCategory.getDisplayName() + "§7.");
                        return true;
                    }

                    String value = args[4];
                    if(!StringUtil.isLong(value)) {
                        player.sendMessage(this.plugin.getDeveloperAPI().getMessage().getPrefix() + "§b" + value + " §7ist kein gültiger Betrag.");
                        return true;
                    }

                    player.sendMessage(this.plugin.getDeveloperAPI().getMessage().getPrefix() + "§7Das Material §b" + material.name().toLowerCase() + " §7wurde der Kategorie " + componentCategory.getDisplayName() + " §7hinzugefügt §8(§7Preis§8: §b" + StringUtil.moneyFormat(Long.parseLong(value)) + "§8)§7.");
                    this.plugin.getPlotComponentService().addComponentType(componentCategory, material, Long.parseLong(value));
                    return true;
                }
                if(args[2].equalsIgnoreCase("update")) {
                    if(!player.hasPermission("noviamc.command.plotaddons.components.update")) {
                        player.sendMessage(this.plugin.getDeveloperAPI().getMessage().getNoPermission());
                        return true;
                    }

                    Material material = Material.getMaterial(args[3].toUpperCase());
                    if(material == null) {
                        player.sendMessage(this.plugin.getDeveloperAPI().getMessage().getPrefix() + "§7Das Material §b" + args[3] + " §7existiert nicht.");
                        player.sendMessage(this.plugin.getDeveloperAPI().getMessage().getPrefix() + "§7Meinst du§8: §b" + new ComparisonUtil<>(args[3].toUpperCase(), Material.values(), Material::name).getBestMatch().toLowerCase());
                        return true;
                    }
                    if(this.plugin.getPlotComponentService().getComponentType(componentCategory, material) == null) {
                        player.sendMessage(this.plugin.getDeveloperAPI().getMessage().getPrefix() + "§7Das Material §b" + material.name().toLowerCase() + " §7ist nicht in der Kategorie " + componentCategory.getDisplayName() + "§7.");
                        return true;
                    }

                    String value = args[4];
                    if(!StringUtil.isLong(value)) {
                        player.sendMessage(this.plugin.getDeveloperAPI().getMessage().getPrefix() + "§b" + value + " §7ist kein gültiger Betrag.");
                        return true;
                    }

                    player.sendMessage(this.plugin.getDeveloperAPI().getMessage().getPrefix() + "§7Das Material §b" + material.name().toLowerCase() + " §7wurde in der Kategorie " + componentCategory.getDisplayName() + " §7aktualisiert §8(§7Neuer Preis§8: §b" + StringUtil.moneyFormat(Long.parseLong(value)) + "§8)§7.");
                    this.plugin.getPlotComponentService().removeComponentType(componentCategory, material);
                    this.plugin.getPlotComponentService().addComponentType(componentCategory, material, Long.parseLong(value));
                    return true;
                }
            }
        }
        player.sendMessage(this.getHelpPage());
        return true;
    }

    private String getHelpPage() {
        String prefix = this.plugin.getDeveloperAPI().getMessage().getPrefix();
        return prefix + "§7§l⚊⚊⚊⚊⚊⚊⚊⚊⚊⚊⚊⚊⚊⚊⚊⚊\n"
                + prefix + "§b/plotaddons components <Kategorie> update <Material> <Preis>\n"
                + prefix + "§b/plotaddons components <Kategorie> add <Material> <Preis>\n"
                + prefix + "§b/plotaddons components <Kategorie> remove <Material>\n"
                + prefix + "§7§l⚊⚊⚊⚊⚊⚊⚊⚊⚊⚊⚊⚊⚊⚊⚊⚊";
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String s, @NotNull String[] args) {
        List<String> list = new ArrayList<>();

        if(!(sender instanceof Player)) return list;

        if(!sender.hasPermission("noviamc.command.plotaddons")) {
            return list;
        }

        if(args.length == 1) {
            list.add("components");
            if(sender.hasPermission("noviamc.command.redstone")) {
                list.add("redstone");
            }
        }
        if(args.length == 2) {
            if(args[0].equalsIgnoreCase("components")) {
                for(PlotComponentCategory category : PlotComponentCategory.values()) {
                    list.add(category.getName());
                }
            }
            if(args[0].equalsIgnoreCase("redstone")) {
                if(sender.hasPermission("noviamc.command.redstone")) {
                    for(RedstonePlot redstonePlot : this.plugin.getPlotRedstoneService().getRedstonePlots()) {
                        list.add(redstonePlot.getOwner());
                        list.add(redstonePlot.getPlotId().toString());
                    }
                }
            }
        }
        if(args.length == 3) {
            if(args[0].equalsIgnoreCase("components")) {
                for(PlotComponentCategory category : PlotComponentCategory.values()) {
                    if(args[1].equalsIgnoreCase(category.getName())) {
                        if(sender.hasPermission("noviamc.command.plotaddons.components.add")) {
                            list.add("add");
                        }
                        if(sender.hasPermission("noviamc.command.plotaddons.components.remove")) {
                            list.add("remove");
                        }
                        if(sender.hasPermission("noviamc.command.plotaddons.components.update")) {
                            list.add("update");
                        }
                        break;
                    }
                }
            }
        }
        if(args.length == 4) {
            if(args[0].equalsIgnoreCase("components")) {
                for(PlotComponentCategory category : PlotComponentCategory.values()) {
                    if(args[1].equalsIgnoreCase(category.getName())) {
                        if(args[2].equalsIgnoreCase("add")) {
                            if(sender.hasPermission("noviamc.command.plotaddons.components.add")) {
                                for(Material material : Material.values()) {
                                    if(this.plugin.getPlotComponentService().getComponentType(category, material) == null) {
                                        list.add(material.name().toLowerCase());
                                    }
                                }
                            }
                        }
                        if(args[2].equalsIgnoreCase("remove") || args[2].equalsIgnoreCase("update")) {
                            if(sender.hasPermission("noviamc.command.plotaddons.components.remove") || sender.hasPermission("noviamc.command.plotaddons.components.update")) {
                                for(PlotComponentType componentType : this.plugin.getPlotComponentService().getComponentTypes().get(category)) {
                                    list.add(componentType.getMaterial().name().toLowerCase());
                                }
                            }
                        }
                        break;
                    }
                }
            }
        }
        if(args.length == 5) {
            if(args[0].equalsIgnoreCase("components")) {
                for(PlotComponentCategory category : PlotComponentCategory.values()) {
                    if(args[1].equalsIgnoreCase(category.getName())) {
                        if(args[2].equalsIgnoreCase("add")) {
                            if(sender.hasPermission("noviamc.command.plotaddons.components.add")) {
                                for(int i = -1; i < 11; i++) {
                                    list.add(String.valueOf(i));
                                }
                            }
                        }
                        if(args[2].equalsIgnoreCase("update")) {
                            if(sender.hasPermission("noviamc.command.plotaddons.components.update")) {
                                Material material = Material.getMaterial(args[3].toUpperCase());
                                if(material != null) {
                                    list.add(String.valueOf(this.plugin.getPlotComponentService().getComponentType(category, material).getPrice()));
                                }
                            }
                        }
                        break;
                    }
                }
            }
        }

        List<String> tabList = new ArrayList<>();
        String currentArg = args[args.length - 1].toLowerCase();
        for(String s1 : list) {
            String s2 = s1.toLowerCase();
            if(s2.startsWith(currentArg)) {
                tabList.add(s1);
            }
        }
        return tabList;
    }
}
