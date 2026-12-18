/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.entity;

import io.papermc.paper.entity.Frictional;
import org.bukkit.Material;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.Vehicle;
import org.bukkit.material.MaterialData;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface Minecart
extends Vehicle,
Frictional {
    public void setDamage(double var1);

    public double getDamage();

    public double getMaxSpeed();

    public void setMaxSpeed(double var1);

    public boolean isSlowWhenEmpty();

    public void setSlowWhenEmpty(boolean var1);

    @NotNull
    public Vector getFlyingVelocityMod();

    public void setFlyingVelocityMod(@NotNull Vector var1);

    @NotNull
    public Vector getDerailedVelocityMod();

    public void setDerailedVelocityMod(@NotNull Vector var1);

    @Deprecated(forRemoval=true, since="1.13")
    public void setDisplayBlock(@Nullable MaterialData var1);

    @Deprecated(forRemoval=true, since="1.13")
    @NotNull
    public MaterialData getDisplayBlock();

    public void setDisplayBlockData(@Nullable BlockData var1);

    @NotNull
    public BlockData getDisplayBlockData();

    public void setDisplayBlockOffset(int var1);

    public int getDisplayBlockOffset();

    @NotNull
    public Material getMinecartMaterial();
}

