// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.lighting;

import net.minecraft.util.Mth;
import java.util.NoSuchElementException;
import it.unimi.dsi.fastutil.HashCommon;
import it.unimi.dsi.fastutil.longs.Long2LongLinkedOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongLinkedOpenHashSet;

public class SpatialLongSet extends LongLinkedOpenHashSet
{
    private final InternalMap map;
    
    public SpatialLongSet(final int expectedSize, final float loadFactor) {
        super(expectedSize, loadFactor);
        this.map = new InternalMap(expectedSize / 64, loadFactor);
    }
    
    @Override
    public boolean add(final long value) {
        return this.map.addBit(value);
    }
    
    @Override
    public boolean rem(final long value) {
        return this.map.removeBit(value);
    }
    
    @Override
    public long removeFirstLong() {
        return this.map.removeFirstBit();
    }
    
    @Override
    public int size() {
        throw new UnsupportedOperationException();
    }
    
    @Override
    public boolean isEmpty() {
        return this.map.isEmpty();
    }
    
    protected static class InternalMap extends Long2LongLinkedOpenHashMap
    {
        private static final int X_BITS;
        private static final int Z_BITS;
        private static final int Y_BITS;
        private static final int Y_OFFSET = 0;
        private static final int Z_OFFSET;
        private static final int X_OFFSET;
        private static final long OUTER_MASK;
        private int lastPos;
        private long lastOuterKey;
        private final int minSize;
        
        public InternalMap(final int minSize, final float loadFactor) {
            super(minSize, loadFactor);
            this.lastPos = -1;
            this.minSize = minSize;
        }
        
        static long getOuterKey(final long value) {
            return value & ~InternalMap.OUTER_MASK;
        }
        
        static int getInnerKey(final long value) {
            final int i = (int)(value >>> InternalMap.X_OFFSET & 0x3L);
            final int i2 = (int)(value >>> 0 & 0x3L);
            final int i3 = (int)(value >>> InternalMap.Z_OFFSET & 0x3L);
            return i << 4 | i3 << 2 | i2;
        }
        
        static long getFullKey(long value, final int trailingZeros) {
            value |= (long)(trailingZeros >>> 4 & 0x3) << InternalMap.X_OFFSET;
            value |= (long)(trailingZeros >>> 2 & 0x3) << InternalMap.Z_OFFSET;
            return value | (long)(trailingZeros >>> 0 & 0x3) << 0;
        }
        
        public boolean addBit(final long value) {
            final long outerKey = getOuterKey(value);
            final int innerKey = getInnerKey(value);
            final long l = 1L << innerKey;
            int i;
            if (outerKey == 0L) {
                if (this.containsNullKey) {
                    return this.replaceBit(this.n, l);
                }
                this.containsNullKey = true;
                i = this.n;
            }
            else {
                if (this.lastPos != -1 && outerKey == this.lastOuterKey) {
                    return this.replaceBit(this.lastPos, l);
                }
                final long[] longs = this.key;
                i = ((int)HashCommon.mix(outerKey) & this.mask);
                for (long l2 = longs[i]; l2 != 0L; l2 = longs[i]) {
                    if (l2 == outerKey) {
                        this.lastPos = i;
                        this.lastOuterKey = outerKey;
                        return this.replaceBit(i, l);
                    }
                    i = (i + 1 & this.mask);
                }
            }
            this.key[i] = outerKey;
            this.value[i] = l;
            if (this.size == 0) {
                final int n = i;
                this.last = n;
                this.first = n;
                this.link[i] = -1L;
            }
            else {
                this.link[this.last] ^= ((this.link[this.last] ^ ((long)i & 0xFFFFFFFFL)) & 0xFFFFFFFFL);
                this.link[i] = (((long)this.last & 0xFFFFFFFFL) << 32 | 0xFFFFFFFFL);
                this.last = i;
            }
            if (this.size++ >= this.maxFill) {
                this.rehash(HashCommon.arraySize(this.size + 1, this.f));
            }
            return false;
        }
        
        private boolean replaceBit(final int index, final long value) {
            final boolean flag = (this.value[index] & value) != 0x0L;
            this.value[index] |= value;
            return flag;
        }
        
        public boolean removeBit(final long value) {
            final long outerKey = getOuterKey(value);
            final int innerKey = getInnerKey(value);
            final long l = 1L << innerKey;
            if (outerKey == 0L) {
                return this.containsNullKey && this.removeFromNullEntry(l);
            }
            if (this.lastPos != -1 && outerKey == this.lastOuterKey) {
                return this.removeFromEntry(this.lastPos, l);
            }
            final long[] longs = this.key;
            int i = (int)HashCommon.mix(outerKey) & this.mask;
            for (long l2 = longs[i]; l2 != 0L; l2 = longs[i]) {
                if (outerKey == l2) {
                    this.lastPos = i;
                    this.lastOuterKey = outerKey;
                    return this.removeFromEntry(i, l);
                }
                i = (i + 1 & this.mask);
            }
            return false;
        }
        
        private boolean removeFromNullEntry(final long value) {
            if ((this.value[this.n] & value) == 0x0L) {
                return false;
            }
            this.value[this.n] &= ~value;
            if (this.value[this.n] != 0L) {
                return true;
            }
            this.containsNullKey = false;
            --this.size;
            this.fixPointers(this.n);
            if (this.size < this.maxFill / 4 && this.n > 16) {
                this.rehash(this.n / 2);
            }
            return true;
        }
        
        private boolean removeFromEntry(final int index, final long value) {
            if ((this.value[index] & value) == 0x0L) {
                return false;
            }
            this.value[index] &= ~value;
            if (this.value[index] != 0L) {
                return true;
            }
            this.lastPos = -1;
            --this.size;
            this.fixPointers(index);
            this.shiftKeys(index);
            if (this.size < this.maxFill / 4 && this.n > 16) {
                this.rehash(this.n / 2);
            }
            return true;
        }
        
        public long removeFirstBit() {
            if (this.size == 0) {
                throw new NoSuchElementException();
            }
            final int i = this.first;
            final long l = this.key[i];
            final int i2 = Long.numberOfTrailingZeros(this.value[i]);
            this.value[i] &= ~(1L << i2);
            if (this.value[i] == 0L) {
                this.removeFirstLong();
                this.lastPos = -1;
            }
            return getFullKey(l, i2);
        }
        
        @Override
        protected void rehash(final int newSize) {
            if (newSize > this.minSize) {
                super.rehash(newSize);
            }
        }
        
        static {
            X_BITS = Mth.log2(60000000);
            Z_BITS = Mth.log2(60000000);
            Y_BITS = 64 - InternalMap.X_BITS - InternalMap.Z_BITS;
            Z_OFFSET = InternalMap.Y_BITS;
            X_OFFSET = InternalMap.Y_BITS + InternalMap.Z_BITS;
            OUTER_MASK = (3L << InternalMap.X_OFFSET | 0x3L | 3L << InternalMap.Z_OFFSET);
        }
    }
}
