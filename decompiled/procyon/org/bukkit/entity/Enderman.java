// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.jetbrains.annotations.Nullable;
import org.bukkit.block.data.BlockData;
import org.jetbrains.annotations.NotNull;
import org.bukkit.material.MaterialData;

public interface Enderman extends Monster
{
    boolean teleportRandomly();
    
    @Deprecated(forRemoval = true, since = "1.13")
    @NotNull
    MaterialData getCarriedMaterial();
    
    @Deprecated(forRemoval = true, since = "1.13")
    void setCarriedMaterial(@NotNull final MaterialData p0);
    
    @Nullable
    BlockData getCarriedBlock();
    
    void setCarriedBlock(@Nullable final BlockData p0);
    
    boolean teleport();
    
    boolean teleportTowards(@NotNull final Entity p0);
    
    boolean isScreaming();
    
    void setScreaming(final boolean p0);
    
    boolean hasBeenStaredAt();
    
    void setHasBeenStaredAt(final boolean p0);
}
