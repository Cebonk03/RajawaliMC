// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.math;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
public interface Position
{
    public static final FinePosition FINE_ZERO = new FinePositionImpl(0.0, 0.0, 0.0);
    public static final BlockPosition BLOCK_ZERO = new BlockPositionImpl(0, 0, 0);
    
    int blockX();
    
    int blockY();
    
    int blockZ();
    
    double x();
    
    double y();
    
    double z();
    
    boolean isBlock();
    
    boolean isFine();
    
    default boolean isFinite() {
        return Double.isFinite(this.x()) && Double.isFinite(this.y()) && Double.isFinite(this.z());
    }
    
    Position offset(final int p0, final int p1, final int p2);
    
    FinePosition offset(final double p0, final double p1, final double p2);
    
    @Contract(value = "-> new", pure = true)
    default FinePosition toCenter() {
        return new FinePositionImpl(this.blockX() + 0.5, this.blockY() + 0.5, this.blockZ() + 0.5);
    }
    
    @Contract(pure = true)
    BlockPosition toBlock();
    
    @Contract(value = "-> new", pure = true)
    default Vector toVector() {
        return new Vector(this.x(), this.y(), this.z());
    }
    
    @Contract(value = "_ -> new", pure = true)
    default Location toLocation(final World world) {
        return new Location(world, this.x(), this.y(), this.z());
    }
    
    @Contract(value = "_, _, _ -> new", pure = true)
    default BlockPosition block(final int x, final int y, final int z) {
        return new BlockPositionImpl(x, y, z);
    }
    
    @Contract(value = "_ -> new", pure = true)
    default BlockPosition block(final Location location) {
        return new BlockPositionImpl(location.getBlockX(), location.getBlockY(), location.getBlockZ());
    }
    
    @Contract(value = "_, _, _ -> new", pure = true)
    default FinePosition fine(final double x, final double y, final double z) {
        return new FinePositionImpl(x, y, z);
    }
    
    @Contract(value = "_ -> new", pure = true)
    default FinePosition fine(final Location location) {
        return new FinePositionImpl(location.getX(), location.getY(), location.getZ());
    }
}
