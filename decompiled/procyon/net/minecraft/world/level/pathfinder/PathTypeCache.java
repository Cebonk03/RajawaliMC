// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.pathfinder;

import it.unimi.dsi.fastutil.HashCommon;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;

public class PathTypeCache
{
    private static final int SIZE = 4096;
    private static final int MASK = 4095;
    private final long[] positions;
    private final PathType[] pathTypes;
    
    public PathTypeCache() {
        this.positions = new long[4096];
        this.pathTypes = new PathType[4096];
    }
    
    public PathType getOrCompute(final BlockGetter level, final BlockPos pos) {
        final long packedBlockPos = pos.asLong();
        final int i = index(packedBlockPos);
        final PathType pathType = this.get(i, packedBlockPos);
        return (pathType != null) ? pathType : this.compute(level, pos, i, packedBlockPos);
    }
    
    private PathType get(final int index, final long pos) {
        return (this.positions[index] == pos) ? this.pathTypes[index] : null;
    }
    
    private PathType compute(final BlockGetter level, final BlockPos pos, final int index, final long packedPos) {
        final PathType pathTypeFromState = WalkNodeEvaluator.getPathTypeFromState(level, pos);
        this.positions[index] = packedPos;
        return this.pathTypes[index] = pathTypeFromState;
    }
    
    public void invalidate(final BlockPos pos) {
        final long packedBlockPos = pos.asLong();
        final int i = index(packedBlockPos);
        if (this.positions[i] == packedBlockPos) {
            this.pathTypes[i] = null;
        }
    }
    
    private static int index(final long packedPos) {
        return (int)HashCommon.mix(packedPos) & 0xFFF;
    }
}
