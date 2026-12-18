/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.block.fluid;

import org.bukkit.Fluid;
import org.bukkit.Location;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.Range;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface FluidData
extends Cloneable {
    public Fluid getFluidType();

    public FluidData clone();

    public Vector computeFlowDirection(Location var1);

    public @Range(from=0L, to=8L) int getLevel();

    public @Range(from=0L, to=1L) float computeHeight(Location var1);

    public boolean isSource();
}

