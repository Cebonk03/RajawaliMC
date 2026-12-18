// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix;

import org.apache.commons.lang3.Validate;
import net.minecraft.util.Mth;

public class PackedBitStorage
{
    private static final int BIT_TO_LONG_SHIFT = 6;
    private final long[] data;
    private final int bits;
    private final long mask;
    private final int size;
    
    public PackedBitStorage(final int bits, final int size) {
        this(bits, size, new long[Mth.roundToward(size * bits, 64) / 64]);
    }
    
    public PackedBitStorage(final int bits, final int size, final long[] data) {
        Validate.inclusiveBetween(1L, 32L, bits);
        this.size = size;
        this.bits = bits;
        this.data = data;
        this.mask = (1L << bits) - 1L;
        final int i = Mth.roundToward(size * bits, 64) / 64;
        if (data.length != i) {
            throw new IllegalArgumentException("Invalid length given for storage, got: " + data.length + " but expected: " + i);
        }
    }
    
    public void set(final int index, final int value) {
        Validate.inclusiveBetween(0L, this.size - 1, index);
        Validate.inclusiveBetween(0L, this.mask, value);
        final int i = index * this.bits;
        final int i2 = i >> 6;
        final int i3 = (index + 1) * this.bits - 1 >> 6;
        final int i4 = i ^ i2 << 6;
        this.data[i2] = ((this.data[i2] & ~(this.mask << i4)) | ((long)value & this.mask) << i4);
        if (i2 != i3) {
            final int i5 = 64 - i4;
            final int i6 = this.bits - i5;
            this.data[i3] = (this.data[i3] >>> i6 << i6 | ((long)value & this.mask) >> i5);
        }
    }
    
    public int get(final int index) {
        Validate.inclusiveBetween(0L, this.size - 1, index);
        final int i = index * this.bits;
        final int i2 = i >> 6;
        final int i3 = (index + 1) * this.bits - 1 >> 6;
        final int i4 = i ^ i2 << 6;
        if (i2 == i3) {
            return (int)(this.data[i2] >>> i4 & this.mask);
        }
        final int i5 = 64 - i4;
        return (int)((this.data[i2] >>> i4 | this.data[i3] << i5) & this.mask);
    }
    
    public long[] getRaw() {
        return this.data;
    }
    
    public int getBits() {
        return this.bits;
    }
}
