// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block.data;

import java.util.Set;
import org.jetbrains.annotations.NotNull;
import org.bukkit.block.BlockFace;

public interface Directional extends BlockData
{
    @NotNull
    BlockFace getFacing();
    
    void setFacing(@NotNull final BlockFace p0);
    
    @NotNull
    Set<BlockFace> getFaces();
}
