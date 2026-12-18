// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.chunk.storage;

import com.google.common.annotations.VisibleForTesting;
import java.util.function.Supplier;
import it.unimi.dsi.fastutil.ints.IntCollection;
import it.unimi.dsi.fastutil.ints.IntArraySet;
import it.unimi.dsi.fastutil.ints.IntSet;
import java.util.BitSet;

public class RegionBitmap
{
    private final BitSet used;
    
    public RegionBitmap() {
        this.used = new BitSet();
    }
    
    public final void copyFrom(final RegionBitmap other) {
        final BitSet thisBitset = this.used;
        final BitSet otherBitset = other.used;
        for (int i = 0; i < Math.max(thisBitset.size(), otherBitset.size()); ++i) {
            thisBitset.set(i, otherBitset.get(i));
        }
    }
    
    public final boolean tryAllocate(final int from, final int length) {
        final BitSet bitset = this.used;
        final int firstSet = bitset.nextSetBit(from);
        if (firstSet > 0 && firstSet < from + length) {
            return false;
        }
        bitset.set(from, from + length);
        return true;
    }
    
    public void force(final int sectorOffset, final int sectorCount) {
        this.used.set(sectorOffset, sectorOffset + sectorCount);
    }
    
    public void free(final int sectorOffset, final int sectorCount) {
        this.used.clear(sectorOffset, sectorOffset + sectorCount);
    }
    
    public int allocate(final int sectorCount) {
        int i = 0;
        int i2;
        while (true) {
            i2 = this.used.nextClearBit(i);
            final int i3 = this.used.nextSetBit(i2);
            if (i3 == -1 || i3 - i2 >= sectorCount) {
                break;
            }
            i = i3;
        }
        this.force(i2, sectorCount);
        return i2;
    }
    
    @VisibleForTesting
    public IntSet getUsed() {
        return this.used.stream().collect((Supplier<IntSet>)IntArraySet::new, IntCollection::add, IntCollection::addAll);
    }
}
