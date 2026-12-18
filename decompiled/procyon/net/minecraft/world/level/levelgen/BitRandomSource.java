// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen;

import net.minecraft.util.RandomSource;

public interface BitRandomSource extends RandomSource
{
    public static final float FLOAT_MULTIPLIER = 5.9604645E-8f;
    public static final double DOUBLE_MULTIPLIER = 1.1102230246251565E-16;
    
    int next(final int p0);
    
    default int nextInt() {
        return this.next(32);
    }
    
    default int nextInt(final int bound) {
        if (bound <= 0) {
            throw new IllegalArgumentException("Bound must be positive");
        }
        if ((bound & bound - 1) == 0x0) {
            return (int)(bound * (long)this.next(31) >> 31);
        }
        int i;
        int i2;
        do {
            i = this.next(31);
            i2 = i % bound;
        } while (i - i2 + (bound - 1) < 0);
        return i2;
    }
    
    default long nextLong() {
        final int i = this.next(32);
        final int i2 = this.next(32);
        final long l = (long)i << 32;
        return l + i2;
    }
    
    default boolean nextBoolean() {
        return this.next(1) != 0;
    }
    
    default float nextFloat() {
        return this.next(24) * 5.9604645E-8f;
    }
    
    default double nextDouble() {
        final int i = this.next(26);
        final int i2 = this.next(27);
        final long l = ((long)i << 27) + i2;
        return l * 1.110223E-16f;
    }
}
