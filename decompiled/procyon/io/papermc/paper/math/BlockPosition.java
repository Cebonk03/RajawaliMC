// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.math;

import org.bukkit.Axis;
import org.jetbrains.annotations.Contract;
import org.bukkit.block.BlockFace;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
public interface BlockPosition extends Position
{
    default double x() {
        return this.blockX();
    }
    
    default double y() {
        return this.blockY();
    }
    
    default double z() {
        return this.blockZ();
    }
    
    default boolean isBlock() {
        return true;
    }
    
    default boolean isFine() {
        return false;
    }
    
    default BlockPosition toBlock() {
        return this;
    }
    
    default BlockPosition offset(final int x, final int y, final int z) {
        return (x == 0 && y == 0 && z == 0) ? this : new BlockPositionImpl(this.blockX() + x, this.blockY() + y, this.blockZ() + z);
    }
    
    default FinePosition offset(final double x, final double y, final double z) {
        return new FinePositionImpl(this.blockX() + x, this.blockY() + y, this.blockZ() + z);
    }
    
    @Contract(value = "_ -> new", pure = true)
    default BlockPosition offset(final BlockFace blockFace) {
        return this.offset(blockFace, 1);
    }
    
    @Contract(pure = true)
    default BlockPosition offset(final BlockFace blockFace, final int amount) {
        return (amount == 0) ? this : new BlockPositionImpl(this.blockX() + blockFace.getModX() * amount, this.blockY() + blockFace.getModY() * amount, this.blockZ() + blockFace.getModZ() * amount);
    }
    
    @Contract(pure = true)
    default BlockPosition offset(final Axis axis, final int amount) {
        BlockPosition blockPosition = null;
        if (amount == 0) {
            blockPosition = this;
        }
        else {
            blockPosition = switch (axis) {
                default -> throw new MatchException(null, null);
                case X -> new BlockPositionImpl(this.blockX() + amount, this.blockY(), this.blockZ());
                case Y -> new BlockPositionImpl(this.blockX(), this.blockY() + amount, this.blockZ());
                case Z -> new BlockPositionImpl(this.blockX(), this.blockY(), this.blockZ() + amount);
            };
        }
        return blockPosition;
    }
}
