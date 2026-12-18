// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.math;

import org.bukkit.util.NumberConversions;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
public interface FinePosition extends Position
{
    default int blockX() {
        return NumberConversions.floor(this.x());
    }
    
    default int blockY() {
        return NumberConversions.floor(this.y());
    }
    
    default int blockZ() {
        return NumberConversions.floor(this.z());
    }
    
    default boolean isBlock() {
        return false;
    }
    
    default boolean isFine() {
        return true;
    }
    
    default BlockPosition toBlock() {
        return new BlockPositionImpl(this.blockX(), this.blockY(), this.blockZ());
    }
    
    default FinePosition offset(final int x, final int y, final int z) {
        return this.offset(x, y, (double)z);
    }
    
    default FinePosition offset(final double x, final double y, final double z) {
        return (x == 0.0 && y == 0.0 && z == 0.0) ? this : new FinePositionImpl(this.x() + x, this.y() + y, this.z() + z);
    }
}
