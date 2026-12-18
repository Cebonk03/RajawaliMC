/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.chunk.storage;

import com.google.common.annotations.VisibleForTesting;
import it.unimi.dsi.fastutil.ints.IntArraySet;
import it.unimi.dsi.fastutil.ints.IntCollection;
import it.unimi.dsi.fastutil.ints.IntSet;
import java.util.BitSet;

public class RegionBitmap {
    private final BitSet used = new BitSet();
    private static transient /* synthetic */ String FSSObYxPWe = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public final void copyFrom(RegionBitmap other) {
        BitSet thisBitset = this.used;
        BitSet otherBitset = other.used;
        for (int i = 0; i < Math.max(thisBitset.size(), otherBitset.size()); ++i) {
            thisBitset.set(i, otherBitset.get(i));
        }
    }

    public final boolean tryAllocate(int from, int length) {
        BitSet bitset = this.used;
        int firstSet = bitset.nextSetBit(from);
        if (firstSet > 0 && firstSet < from + length) {
            return false;
        }
        bitset.set(from, from + length);
        return true;
    }

    public void force(int sectorOffset, int sectorCount) {
        this.used.set(sectorOffset, sectorOffset + sectorCount);
    }

    public void free(int sectorOffset, int sectorCount) {
        this.used.clear(sectorOffset, sectorOffset + sectorCount);
    }

    public int allocate(int sectorCount) {
        int i = 0;
        while (true) {
            int i1;
            int i2;
            if ((i2 = this.used.nextSetBit(i1 = this.used.nextClearBit(i))) == -1 || i2 - i1 >= sectorCount) {
                this.force(i1, sectorCount);
                return i1;
            }
            i = i2;
        }
    }

    @VisibleForTesting
    public IntSet getUsed() {
        return this.used.stream().collect(IntArraySet::new, IntCollection::add, IntCollection::addAll);
    }
}

