// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.command.brigadier.argument.position;

import io.papermc.paper.math.Position;
import io.papermc.paper.math.FinePosition;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
public interface ColumnFinePosition
{
    double x();
    
    double z();
    
    default FinePosition toPosition(final double y) {
        return Position.fine(this.x(), y, this.z());
    }
}
