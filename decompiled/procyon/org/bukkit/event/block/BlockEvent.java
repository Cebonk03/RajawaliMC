// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.block;

import org.jetbrains.annotations.NotNull;
import org.bukkit.block.Block;
import org.bukkit.event.Event;

public abstract class BlockEvent extends Event
{
    protected Block block;
    
    protected BlockEvent(@NotNull final Block block) {
        this.block = block;
    }
    
    @NotNull
    public final Block getBlock() {
        return this.block;
    }
}
