// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

import ca.spottedleaf.concurrentutil.util.IntegerUtil;
import it.unimi.dsi.fastutil.shorts.ShortArrayList;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.function.IntConsumer;

public class SimpleBitStorage implements BitStorage
{
    private static final int[] MAGIC;
    private final long[] data;
    private final int bits;
    private final long mask;
    private final int size;
    private final int valuesPerLong;
    private final int divideMul;
    private final int divideAdd;
    private final int divideShift;
    private static final int[] BETTER_MAGIC;
    private final int magic;
    private final int mulBits;
    
    public SimpleBitStorage(final int bits, final int size, final int[] data) {
        this(bits, size);
        int i = 0;
        int i2;
        for (i2 = 0; i2 <= size - this.valuesPerLong; i2 += this.valuesPerLong) {
            long l = 0L;
            for (int i3 = this.valuesPerLong - 1; i3 >= 0; --i3) {
                l <<= bits;
                l |= ((long)data[i2 + i3] & this.mask);
            }
            this.data[i++] = l;
        }
        final int i4 = size - i2;
        if (i4 > 0) {
            long l2 = 0L;
            for (int i5 = i4 - 1; i5 >= 0; --i5) {
                l2 <<= bits;
                l2 |= ((long)data[i2 + i5] & this.mask);
            }
            this.data[i] = l2;
        }
    }
    
    public SimpleBitStorage(final int bits, final int size) {
        this(bits, size, (long[])null);
    }
    
    public SimpleBitStorage(final int bits, final int size, final long[] data) {
        this.size = size;
        this.bits = bits;
        this.mask = (1L << bits) - 1L;
        this.valuesPerLong = (char)(64 / bits);
        final int i = 3 * (this.valuesPerLong - 1);
        this.divideMul = SimpleBitStorage.MAGIC[i + 0];
        this.divideAdd = SimpleBitStorage.MAGIC[i + 1];
        this.divideShift = SimpleBitStorage.MAGIC[i + 2];
        final int i2 = (size + this.valuesPerLong - 1) / this.valuesPerLong;
        if (data != null) {
            if (data.length != i2) {
                throw new InitializationException("Invalid length given for storage, got: " + data.length + " but expected: " + i2);
            }
            this.data = data;
        }
        else {
            this.data = new long[i2];
        }
        this.magic = SimpleBitStorage.BETTER_MAGIC[this.bits];
        this.mulBits = 64 / this.bits * this.bits;
        if (this.size > 4096) {
            throw new IllegalStateException("Size > 4096 not supported");
        }
    }
    
    private int cellIndex(final int index) {
        return (int)(index * Integer.toUnsignedLong(this.divideMul) + Integer.toUnsignedLong(this.divideAdd) >> 32 >> this.divideShift);
    }
    
    @Override
    public final int getAndSet(final int index, final int value) {
        final int full = this.magic * index;
        final int divQ = full >>> 20;
        final int divR = (full & 0xFFFFF) * this.mulBits >>> 20;
        final long[] dataArray = this.data;
        final long data = dataArray[divQ];
        final long mask = this.mask;
        final long write = (data & ~(mask << divR)) | ((long)value & mask) << divR;
        dataArray[divQ] = write;
        return (int)(data >>> divR & mask);
    }
    
    @Override
    public final void set(final int index, final int value) {
        final int full = this.magic * index;
        final int divQ = full >>> 20;
        final int divR = (full & 0xFFFFF) * this.mulBits >>> 20;
        final long[] dataArray = this.data;
        final long data = dataArray[divQ];
        final long mask = this.mask;
        final long write = (data & ~(mask << divR)) | ((long)value & mask) << divR;
        dataArray[divQ] = write;
    }
    
    @Override
    public final int get(final int index) {
        final int full = this.magic * index;
        final int divQ = full >>> 20;
        final int divR = (full & 0xFFFFF) * this.mulBits >>> 20;
        return (int)(this.data[divQ] >>> divR & this.mask);
    }
    
    @Override
    public long[] getRaw() {
        return this.data;
    }
    
    @Override
    public int getSize() {
        return this.size;
    }
    
    @Override
    public int getBits() {
        return this.bits;
    }
    
    @Override
    public void getAll(final IntConsumer consumer) {
        int i = 0;
        for (long l : this.data) {
            for (int i2 = 0; i2 < this.valuesPerLong; ++i2) {
                consumer.accept((int)(l & this.mask));
                l >>= this.bits;
                if (++i >= this.size) {
                    return;
                }
            }
        }
    }
    
    @Override
    public void unpack(final int[] array) {
        final int i = this.data.length;
        int i2 = 0;
        for (int i3 = 0; i3 < i - 1; ++i3) {
            long l = this.data[i3];
            for (int i4 = 0; i4 < this.valuesPerLong; ++i4) {
                array[i2 + i4] = (int)(l & this.mask);
                l >>= this.bits;
            }
            i2 += this.valuesPerLong;
        }
        int i3 = this.size - i2;
        if (i3 > 0) {
            long l = this.data[i - 1];
            for (int i4 = 0; i4 < i3; ++i4) {
                array[i2 + i4] = (int)(l & this.mask);
                l >>= this.bits;
            }
        }
    }
    
    @Override
    public BitStorage copy() {
        return new SimpleBitStorage(this.bits, this.size, this.data.clone());
    }
    
    @Override
    public final Int2ObjectOpenHashMap<ShortArrayList> moonrise$countEntries() {
        final int valuesPerLong = this.valuesPerLong;
        final int bits = this.bits;
        final long mask = (1L << bits) - 1L;
        final int size = this.size;
        if (bits <= 6) {
            final ShortArrayList[] byId = new ShortArrayList[1 << bits];
            final Int2ObjectOpenHashMap<ShortArrayList> ret = new Int2ObjectOpenHashMap<ShortArrayList>(1 << bits);
            int index = 0;
            for (long value : this.data) {
                int li = 0;
                do {
                    final int paletteIdx = (int)(value & mask);
                    value >>= bits;
                    ++li;
                    final ShortArrayList coords = byId[paletteIdx];
                    if (coords != null) {
                        coords.add((short)(index++));
                    }
                    else {
                        final ShortArrayList newCoords = new ShortArrayList(64);
                        (byId[paletteIdx] = newCoords).add((short)(index++));
                        ret.put(paletteIdx, newCoords);
                    }
                } while (li < valuesPerLong && index < size);
            }
            return ret;
        }
        final Int2ObjectOpenHashMap<ShortArrayList> ret2 = new Int2ObjectOpenHashMap<ShortArrayList>(64);
        int index2 = 0;
        for (long value2 : this.data) {
            int li2 = 0;
            do {
                final int paletteIdx2 = (int)(value2 & mask);
                value2 >>= bits;
                ++li2;
                ret2.computeIfAbsent(paletteIdx2, key -> new ShortArrayList(64)).add((short)(index2++));
            } while (li2 < valuesPerLong && index2 < size);
        }
        return ret2;
    }
    
    static {
        MAGIC = new int[] { -1, -1, 0, Integer.MIN_VALUE, 0, 0, 1431655765, 1431655765, 0, Integer.MIN_VALUE, 0, 1, 858993459, 858993459, 0, 715827882, 715827882, 0, 613566756, 613566756, 0, Integer.MIN_VALUE, 0, 2, 477218588, 477218588, 0, 429496729, 429496729, 0, 390451572, 390451572, 0, 357913941, 357913941, 0, 330382099, 330382099, 0, 306783378, 306783378, 0, 286331153, 286331153, 0, Integer.MIN_VALUE, 0, 3, 252645135, 252645135, 0, 238609294, 238609294, 0, 226050910, 226050910, 0, 214748364, 214748364, 0, 204522252, 204522252, 0, 195225786, 195225786, 0, 186737708, 186737708, 0, 178956970, 178956970, 0, 171798691, 171798691, 0, 165191049, 165191049, 0, 159072862, 159072862, 0, 153391689, 153391689, 0, 148102320, 148102320, 0, 143165576, 143165576, 0, 138547332, 138547332, 0, Integer.MIN_VALUE, 0, 4, 130150524, 130150524, 0, 126322567, 126322567, 0, 122713351, 122713351, 0, 119304647, 119304647, 0, 116080197, 116080197, 0, 113025455, 113025455, 0, 110127366, 110127366, 0, 107374182, 107374182, 0, 104755299, 104755299, 0, 102261126, 102261126, 0, 99882960, 99882960, 0, 97612893, 97612893, 0, 95443717, 95443717, 0, 93368854, 93368854, 0, 91382282, 91382282, 0, 89478485, 89478485, 0, 87652393, 87652393, 0, 85899345, 85899345, 0, 84215045, 84215045, 0, 82595524, 82595524, 0, 81037118, 81037118, 0, 79536431, 79536431, 0, 78090314, 78090314, 0, 76695844, 76695844, 0, 75350303, 75350303, 0, 74051160, 74051160, 0, 72796055, 72796055, 0, 71582788, 71582788, 0, 70409299, 70409299, 0, 69273666, 69273666, 0, 68174084, 68174084, 0, Integer.MIN_VALUE, 0, 5 };
        BETTER_MAGIC = new int[33];
        for (int bits = 1; bits < SimpleBitStorage.BETTER_MAGIC.length; ++bits) {
            SimpleBitStorage.BETTER_MAGIC[bits] = (int)IntegerUtil.getUnsignedDivisorMagic(64L / bits, 20);
        }
    }
    
    public static class InitializationException extends RuntimeException
    {
        InitializationException(final String message) {
            super(message);
        }
    }
}
