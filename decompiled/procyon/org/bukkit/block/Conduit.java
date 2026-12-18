// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block;

import org.bukkit.util.BoundingBox;
import org.jetbrains.annotations.Nullable;
import org.bukkit.entity.LivingEntity;
import org.jetbrains.annotations.NotNull;
import java.util.Collection;

public interface Conduit extends TileState
{
    boolean isActive();
    
    boolean isHunting();
    
    @NotNull
    Collection<Block> getFrameBlocks();
    
    int getFrameBlockCount();
    
    int getRange();
    
    boolean setTarget(@Nullable final LivingEntity p0);
    
    @Nullable
    LivingEntity getTarget();
    
    boolean hasTarget();
    
    @NotNull
    BoundingBox getHuntingArea();
}
