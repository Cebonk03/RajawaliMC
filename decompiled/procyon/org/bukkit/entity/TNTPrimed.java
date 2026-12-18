// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.jetbrains.annotations.NotNull;
import org.bukkit.block.data.BlockData;
import org.bukkit.Location;
import org.jetbrains.annotations.Nullable;

public interface TNTPrimed extends Explosive
{
    void setFuseTicks(final int p0);
    
    int getFuseTicks();
    
    @Nullable
    Entity getSource();
    
    void setSource(@Nullable final Entity p0);
    
    @Deprecated
    default Location getSourceLoc() {
        return this.getOrigin();
    }
    
    void setBlockData(@NotNull final BlockData p0);
    
    @NotNull
    BlockData getBlockData();
}
