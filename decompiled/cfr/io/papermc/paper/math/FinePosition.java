/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.math;

import io.papermc.paper.math.BlockPosition;
import io.papermc.paper.math.BlockPositionImpl;
import io.papermc.paper.math.FinePositionImpl;
import io.papermc.paper.math.Position;
import org.bukkit.util.NumberConversions;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
public interface FinePosition
extends Position {
    @Override
    default public int blockX() {
        return NumberConversions.floor(this.x());
    }

    @Override
    default public int blockY() {
        return NumberConversions.floor(this.y());
    }

    @Override
    default public int blockZ() {
        return NumberConversions.floor(this.z());
    }

    @Override
    default public boolean isBlock() {
        return false;
    }

    @Override
    default public boolean isFine() {
        return true;
    }

    @Override
    default public BlockPosition toBlock() {
        return new BlockPositionImpl(this.blockX(), this.blockY(), this.blockZ());
    }

    @Override
    default public FinePosition offset(int x, int y, int z) {
        return this.offset((double)x, (double)y, (double)z);
    }

    @Override
    default public FinePosition offset(double x, double y, double z) {
        return x == 0.0 && y == 0.0 && z == 0.0 ? this : new FinePositionImpl(this.x() + x, this.y() + y, this.z() + z);
    }
}

