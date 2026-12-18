// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.chunk.status;

import java.util.Locale;
import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.ImmutableList;

public final class ChunkDependencies
{
    private final ImmutableList<ChunkStatus> dependencyByRadius;
    private final int[] radiusByDependency;
    
    public ChunkDependencies(final ImmutableList<ChunkStatus> dependencyByRadius) {
        this.dependencyByRadius = dependencyByRadius;
        final int i = dependencyByRadius.isEmpty() ? 0 : (dependencyByRadius.getFirst().getIndex() + 1);
        this.radiusByDependency = new int[i];
        for (int i2 = 0; i2 < dependencyByRadius.size(); ++i2) {
            final ChunkStatus chunkStatus = dependencyByRadius.get(i2);
            for (int index = chunkStatus.getIndex(), i3 = 0; i3 <= index; ++i3) {
                this.radiusByDependency[i3] = i2;
            }
        }
    }
    
    @VisibleForTesting
    public ImmutableList<ChunkStatus> asList() {
        return this.dependencyByRadius;
    }
    
    public int size() {
        return this.dependencyByRadius.size();
    }
    
    public int getRadiusOf(final ChunkStatus status) {
        final int index = status.getIndex();
        if (index >= this.radiusByDependency.length) {
            throw new IllegalArgumentException(String.format(Locale.ROOT, "Requesting a ChunkStatus(%s) outside of dependency range(%s)", status, this.dependencyByRadius));
        }
        return this.radiusByDependency[index];
    }
    
    public int getRadius() {
        return Math.max(0, this.dependencyByRadius.size() - 1);
    }
    
    public ChunkStatus get(final int radius) {
        return this.dependencyByRadius.get(radius);
    }
    
    @Override
    public String toString() {
        return this.dependencyByRadius.toString();
    }
}
