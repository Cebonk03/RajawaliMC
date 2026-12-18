// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.structure;

import org.jetbrains.annotations.NotNull;
import org.bukkit.block.BlockState;
import java.util.List;

public interface Palette
{
    @NotNull
    List<BlockState> getBlocks();
    
    int getBlockCount();
}
