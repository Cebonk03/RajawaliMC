// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.bukkit.Material;
import org.bukkit.block.data.BlockData;
import org.jetbrains.annotations.Nullable;
import org.bukkit.material.MaterialData;
import org.jetbrains.annotations.NotNull;
import org.bukkit.util.Vector;
import io.papermc.paper.entity.Frictional;

public interface Minecart extends Vehicle, Frictional
{
    void setDamage(final double p0);
    
    double getDamage();
    
    double getMaxSpeed();
    
    void setMaxSpeed(final double p0);
    
    boolean isSlowWhenEmpty();
    
    void setSlowWhenEmpty(final boolean p0);
    
    @NotNull
    Vector getFlyingVelocityMod();
    
    void setFlyingVelocityMod(@NotNull final Vector p0);
    
    @NotNull
    Vector getDerailedVelocityMod();
    
    void setDerailedVelocityMod(@NotNull final Vector p0);
    
    @Deprecated(forRemoval = true, since = "1.13")
    void setDisplayBlock(@Nullable final MaterialData p0);
    
    @Deprecated(forRemoval = true, since = "1.13")
    @NotNull
    MaterialData getDisplayBlock();
    
    void setDisplayBlockData(@Nullable final BlockData p0);
    
    @NotNull
    BlockData getDisplayBlockData();
    
    void setDisplayBlockOffset(final int p0);
    
    int getDisplayBlockOffset();
    
    @NotNull
    Material getMinecartMaterial();
}
