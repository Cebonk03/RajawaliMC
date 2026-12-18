// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.level;

import com.google.common.annotations.VisibleForTesting;
import java.util.function.Consumer;
import net.minecraft.world.level.ChunkPos;

public interface ChunkTrackingView
{
    public static final ChunkTrackingView EMPTY = new ChunkTrackingView() {
        @Override
        public boolean contains(final int x, final int z, final boolean includeOuterChunksAdjacentToViewBorder) {
            return false;
        }
        
        @Override
        public void forEach(final Consumer<ChunkPos> action) {
        }
    };
    
    default ChunkTrackingView of(final ChunkPos center, final int viewDistance) {
        return new Positioned(center, viewDistance);
    }
    
    default void difference(final ChunkTrackingView oldChunkTrackingView, final ChunkTrackingView newChunkTrackingView, final Consumer<ChunkPos> chunkMarker, final Consumer<ChunkPos> chunkDropper) {
        if (!oldChunkTrackingView.equals(newChunkTrackingView)) {
            if (oldChunkTrackingView instanceof final Positioned positioned) {
                if (newChunkTrackingView instanceof final Positioned positioned2) {
                    if (positioned.squareIntersects(positioned2)) {
                        final int min = Math.min(positioned.minX(), positioned2.minX());
                        final int min2 = Math.min(positioned.minZ(), positioned2.minZ());
                        final int max = Math.max(positioned.maxX(), positioned2.maxX());
                        final int max2 = Math.max(positioned.maxZ(), positioned2.maxZ());
                        for (int i = min; i <= max; ++i) {
                            for (int i2 = min2; i2 <= max2; ++i2) {
                                final boolean flag = positioned.contains(i, i2);
                                final boolean flag2 = positioned2.contains(i, i2);
                                if (flag != flag2) {
                                    if (flag2) {
                                        chunkMarker.accept(new ChunkPos(i, i2));
                                    }
                                    else {
                                        chunkDropper.accept(new ChunkPos(i, i2));
                                    }
                                }
                            }
                        }
                        return;
                    }
                }
            }
            oldChunkTrackingView.forEach(chunkDropper);
            newChunkTrackingView.forEach(chunkMarker);
        }
    }
    
    default boolean contains(final ChunkPos chunkPos) {
        return this.contains(chunkPos.x, chunkPos.z);
    }
    
    default boolean contains(final int x, final int z) {
        return this.contains(x, z, true);
    }
    
    boolean contains(final int p0, final int p1, final boolean p2);
    
    void forEach(final Consumer<ChunkPos> p0);
    
    default boolean isInViewDistance(final int x, final int z) {
        return this.contains(x, z, false);
    }
    
    default boolean isInViewDistance(final int centerX, final int centerZ, final int viewDistance, final int x, final int z) {
        return isWithinDistance(centerX, centerZ, viewDistance, x, z, false);
    }
    
    default boolean isWithinDistance(final int centerX, final int centerZ, final int viewDistance, final int x, final int z, final boolean includeOuterChunksAdjacentToViewBorder) {
        final int i = includeOuterChunksAdjacentToViewBorder ? 2 : 1;
        final long l = Math.max(0, Math.abs(x - centerX) - i);
        final long l2 = Math.max(0, Math.abs(z - centerZ) - i);
        final long l3 = l * l + l2 * l2;
        final int i2 = viewDistance * viewDistance;
        return l3 < i2;
    }
    
    record Positioned(ChunkPos center, int viewDistance) implements ChunkTrackingView {
        int minX() {
            return this.center.x - this.viewDistance - 1;
        }
        
        int minZ() {
            return this.center.z - this.viewDistance - 1;
        }
        
        int maxX() {
            return this.center.x + this.viewDistance + 1;
        }
        
        int maxZ() {
            return this.center.z + this.viewDistance + 1;
        }
        
        @VisibleForTesting
        protected boolean squareIntersects(final Positioned other) {
            return this.minX() <= other.maxX() && this.maxX() >= other.minX() && this.minZ() <= other.maxZ() && this.maxZ() >= other.minZ();
        }
        
        @Override
        public boolean contains(final int x, final int z, final boolean includeOuterChunksAdjacentToViewBorder) {
            return ChunkTrackingView.isWithinDistance(this.center.x, this.center.z, this.viewDistance, x, z, includeOuterChunksAdjacentToViewBorder);
        }
        
        @Override
        public void forEach(final Consumer<ChunkPos> action) {
            for (int i = this.minX(); i <= this.maxX(); ++i) {
                for (int i2 = this.minZ(); i2 <= this.maxZ(); ++i2) {
                    if (this.contains(i, i2)) {
                        action.accept(new ChunkPos(i, i2));
                    }
                }
            }
        }
    }
}
