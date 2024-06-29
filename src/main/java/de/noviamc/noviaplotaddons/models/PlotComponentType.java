package de.noviamc.noviaplotaddons.models;

import org.bukkit.Material;

public class PlotComponentType {

    private final Material material;

    private final long price;

    public PlotComponentType(Material material, long price) {
        this.material = material;
        this.price = price;
    }

    public Material getMaterial() {
        return this.material;
    }

    public long getPrice() {
        return this.price;
    }
}
