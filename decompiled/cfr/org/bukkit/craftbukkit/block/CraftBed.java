/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.block;

import net.minecraft.world.level.block.entity.BedBlockEntity;
import org.bukkit.DyeColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Bed;
import org.bukkit.craftbukkit.block.CraftBlockEntityState;

public class CraftBed
extends CraftBlockEntityState<BedBlockEntity>
implements Bed {
    private static transient /* synthetic */ String rBNGGfLAGe = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftBed(World world, BedBlockEntity blockEntity) {
        super(world, blockEntity);
    }

    protected CraftBed(CraftBed state, Location location) {
        super(state, location);
    }

    @Override
    public DyeColor getColor() {
        return switch (this.getType()) {
            case Material.BLACK_BED -> DyeColor.BLACK;
            case Material.BLUE_BED -> DyeColor.BLUE;
            case Material.BROWN_BED -> DyeColor.BROWN;
            case Material.CYAN_BED -> DyeColor.CYAN;
            case Material.GRAY_BED -> DyeColor.GRAY;
            case Material.GREEN_BED -> DyeColor.GREEN;
            case Material.LIGHT_BLUE_BED -> DyeColor.LIGHT_BLUE;
            case Material.LIGHT_GRAY_BED -> DyeColor.LIGHT_GRAY;
            case Material.LIME_BED -> DyeColor.LIME;
            case Material.MAGENTA_BED -> DyeColor.MAGENTA;
            case Material.ORANGE_BED -> DyeColor.ORANGE;
            case Material.PINK_BED -> DyeColor.PINK;
            case Material.PURPLE_BED -> DyeColor.PURPLE;
            case Material.RED_BED -> DyeColor.RED;
            case Material.WHITE_BED -> DyeColor.WHITE;
            case Material.YELLOW_BED -> DyeColor.YELLOW;
            default -> throw new IllegalArgumentException("Unknown DyeColor for " + String.valueOf(this.getType()));
        };
    }

    @Override
    public void setColor(DyeColor color) {
        throw new UnsupportedOperationException("Must set block type to appropriate bed colour");
    }

    @Override
    public CraftBed copy() {
        return new CraftBed(this, null);
    }

    @Override
    public CraftBed copy(Location location) {
        return new CraftBed(this, location);
    }
}

