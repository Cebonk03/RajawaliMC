// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.phys.shapes;

import it.unimi.dsi.fastutil.doubles.DoubleArrays;
import it.unimi.dsi.fastutil.doubles.AbstractDoubleList;

public final class OffsetDoubleList extends AbstractDoubleList
{
    public final double[] src;
    public final int size;
    public final double offset;
    
    public OffsetDoubleList(final double[] src, final double offset) {
        this.src = src;
        this.offset = offset;
        this.size = src.length;
    }
    
    public OffsetDoubleList(final double[] src, final double offset, final int size) {
        this.src = src;
        this.offset = offset;
        this.size = size;
    }
    
    @Override
    public double getDouble(final int value) {
        return this.src[value] + this.offset;
    }
    
    @Override
    public int size() {
        return this.size;
    }
    
    public double[] extractRawArray() {
        final int expected = this.size;
        if (expected == 0) {
            return DoubleArrays.EMPTY_ARRAY;
        }
        final double[] raw = this.src;
        if (raw.length == expected) {
            return raw;
        }
        final double[] copy = new double[expected];
        System.arraycopy(raw, 0, copy, 0, expected);
        return copy;
    }
}
