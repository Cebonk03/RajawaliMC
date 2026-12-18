// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block.data.type;

import java.util.Set;
import org.jetbrains.annotations.NotNull;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.AnaloguePowerable;

public interface RedstoneWire extends AnaloguePowerable
{
    @NotNull
    Connection getFace(@NotNull final BlockFace p0);
    
    void setFace(@NotNull final BlockFace p0, @NotNull final Connection p1);
    
    @NotNull
    Set<BlockFace> getAllowedFaces();
    
    public enum Connection
    {
        UP, 
        SIDE, 
        NONE;
    }
}
