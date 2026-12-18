// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block.data;

import org.jetbrains.annotations.NotNull;
import org.bukkit.block.BlockFace;

public interface Rotatable extends BlockData
{
    @NotNull
    BlockFace getRotation();
    
    void setRotation(@NotNull final BlockFace p0);
}
