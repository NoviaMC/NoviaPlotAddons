package de.noviamc.noviaplotaddons.utils;

import org.bukkit.Material;

public enum PlotComponentCategory {
    GENERAL("general", "§6§lAllgemein", 2, Material.TNT),
    WOOD("wood", "§6§lHolz", 3, Material.SPRUCE_LOG),
    CONCRETE("concrete", "§6§lBeton", 4, Material.WHITE_CONCRETE),
    ORES("ores", "§6§lErze", 5, Material.DIAMOND_ORE),
    SPECIAL("special", "§6§lSpezial", 6, Material.BEACON);

    private final String name;

    private final String displayName;

    private final int slot;

    private final Material preview;

    PlotComponentCategory(String name, String displayName, int slot, Material preview) {
        this.name = name;
        this.displayName = displayName;
        this.slot = slot;
        this.preview = preview;
    }

    public String getName() {
        return name;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getSlot() {
        return slot;
    }

    public Material getPreview() {
        return preview;
    }

    public static PlotComponentCategory of(String name) {
        for(PlotComponentCategory category : PlotComponentCategory.values()) {
            if(category.getName().equals(name)) {
                return category;
            }
        }
        return null;
    }
}
