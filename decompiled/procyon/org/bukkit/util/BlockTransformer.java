// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.util;

import org.bukkit.block.BlockState;
import org.jetbrains.annotations.NotNull;
import org.bukkit.generator.LimitedRegion;
import org.jetbrains.annotations.ApiStatus;

@FunctionalInterface
@ApiStatus.Experimental
public interface BlockTransformer
{
    @NotNull
    BlockState transform(@NotNull final LimitedRegion p0, final int p1, final int p2, final int p3, @NotNull final BlockState p4, @NotNull final TransformationState p5);
    
    public interface TransformationState
    {
        @NotNull
        BlockState getOriginal();
        
        @NotNull
        BlockState getWorld();
    }
}
