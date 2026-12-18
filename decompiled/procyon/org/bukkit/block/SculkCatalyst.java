// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block;

import io.papermc.paper.math.Position;
import org.jetbrains.annotations.NotNull;

public interface SculkCatalyst extends TileState
{
    void bloom(@NotNull final Block p0, final int p1);
    
    void bloom(@NotNull final Position p0, final int p1);
}
