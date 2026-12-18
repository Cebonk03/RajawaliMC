// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.block;

import org.bukkit.FluidCollisionMode;
import org.jetbrains.annotations.NotNull;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Block;

@Deprecated(forRemoval = true, since = "1.19.3")
public class TargetBlockInfo
{
    private final Block block;
    private final BlockFace blockFace;
    
    public TargetBlockInfo(@NotNull final Block block, @NotNull final BlockFace blockFace) {
        this.block = block;
        this.blockFace = blockFace;
    }
    
    @NotNull
    public Block getBlock() {
        return this.block;
    }
    
    @NotNull
    public BlockFace getBlockFace() {
        return this.blockFace;
    }
    
    @NotNull
    public Block getRelativeBlock() {
        return this.block.getRelative(this.blockFace);
    }
    
    @Deprecated(forRemoval = true, since = "1.19.3")
    public enum FluidMode
    {
        NEVER(FluidCollisionMode.NEVER), 
        SOURCE_ONLY(FluidCollisionMode.SOURCE_ONLY), 
        ALWAYS(FluidCollisionMode.ALWAYS);
        
        public final FluidCollisionMode bukkit;
        
        private FluidMode(final FluidCollisionMode bukkit) {
            this.bukkit = bukkit;
        }
    }
}
