// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block;

import org.jetbrains.annotations.Nullable;
import org.bukkit.entity.Entity;

public interface Bell extends TileState
{
    boolean ring(@Nullable final Entity p0, @Nullable final BlockFace p1);
    
    default boolean ring(@Nullable final Entity entity) {
        return this.ring(entity, null);
    }
    
    default boolean ring(@Nullable final BlockFace direction) {
        return this.ring(null, direction);
    }
    
    default boolean ring() {
        return this.ring(null, null);
    }
    
    boolean isShaking();
    
    int getShakingTicks();
    
    boolean isResonating();
    
    int getResonatingTicks();
}
