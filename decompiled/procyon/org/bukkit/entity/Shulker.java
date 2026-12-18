// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.jetbrains.annotations.NotNull;
import org.bukkit.block.BlockFace;
import org.bukkit.material.Colorable;

public interface Shulker extends Golem, Colorable, Enemy
{
    float getPeek();
    
    void setPeek(final float p0);
    
    @NotNull
    BlockFace getAttachedFace();
    
    void setAttachedFace(@NotNull final BlockFace p0);
}
