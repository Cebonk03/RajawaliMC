// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.material;

import org.jetbrains.annotations.NotNull;
import org.bukkit.block.BlockFace;

public interface Directional
{
    void setFacingDirection(@NotNull final BlockFace p0);
    
    @NotNull
    BlockFace getFacing();
}
