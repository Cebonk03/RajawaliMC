// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.chunk;

import net.minecraft.core.BlockPos;
import java.util.stream.Stream;
import net.minecraft.world.level.ChunkPos;
import java.util.BitSet;

public class CarvingMask
{
    private final int minY;
    private final BitSet mask;
    private Mask additionalMask;
    
    public CarvingMask(final int mask, final int minY) {
        this.additionalMask = ((x, y, z) -> false);
        this.minY = minY;
        this.mask = new BitSet(256 * mask);
    }
    
    public void setAdditionalMask(final Mask additionalMask) {
        this.additionalMask = additionalMask;
    }
    
    public CarvingMask(final long[] mask, final int minY) {
        this.additionalMask = ((x, y, z) -> false);
        this.minY = minY;
        this.mask = BitSet.valueOf(mask);
    }
    
    private int getIndex(final int x, final int y, final int z) {
        return (x & 0xF) | (z & 0xF) << 4 | y - this.minY << 8;
    }
    
    public void set(final int x, final int y, final int z) {
        this.mask.set(this.getIndex(x, y, z));
    }
    
    public boolean get(final int x, final int y, final int z) {
        return this.additionalMask.test(x, y, z) || this.mask.get(this.getIndex(x, y, z));
    }
    
    public Stream<BlockPos> stream(final ChunkPos pos) {
        return this.mask.stream().mapToObj(longPosition -> {
            final int i = longPosition & 0xF;
            final int i2 = longPosition >> 4 & 0xF;
            final int i3 = longPosition >> 8;
            return pos.getBlockAt(i, i3 + this.minY, i2);
        });
    }
    
    public long[] toArray() {
        return this.mask.toLongArray();
    }
    
    public interface Mask
    {
        boolean test(final int p0, final int p1, final int p2);
    }
}
