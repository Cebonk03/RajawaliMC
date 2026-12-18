// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.block;

import org.bukkit.block.BlockFace;
import org.bukkit.block.data.BlockData;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.TileState;

@NullMarked
public interface MovingPiston extends TileState
{
    BlockData getMovingBlock();
    
    BlockFace getDirection();
    
    boolean isExtending();
    
    boolean isPistonHead();
}
