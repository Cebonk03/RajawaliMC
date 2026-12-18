// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.command.brigadier.argument.position;

import io.papermc.paper.math.Position;
import io.papermc.paper.math.BlockPosition;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
public interface ColumnBlockPosition
{
    int blockX();
    
    int blockZ();
    
    default BlockPosition toPosition(final int y) {
        return Position.block(this.blockX(), y, this.blockZ());
    }
}
