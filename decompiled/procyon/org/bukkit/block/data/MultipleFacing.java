// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block.data;

import java.util.Set;
import org.jetbrains.annotations.NotNull;
import org.bukkit.block.BlockFace;

public interface MultipleFacing extends BlockData
{
    boolean hasFace(@NotNull final BlockFace p0);
    
    void setFace(@NotNull final BlockFace p0, final boolean p1);
    
    @NotNull
    Set<BlockFace> getFaces();
    
    @NotNull
    Set<BlockFace> getAllowedFaces();
}
