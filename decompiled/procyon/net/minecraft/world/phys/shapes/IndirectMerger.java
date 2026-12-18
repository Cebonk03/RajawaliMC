// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.phys.shapes;

import it.unimi.dsi.fastutil.doubles.DoubleLists;
import it.unimi.dsi.fastutil.doubles.DoubleArrayList;
import it.unimi.dsi.fastutil.doubles.DoubleList;

public class IndirectMerger implements IndexMerger
{
    private static final DoubleList EMPTY;
    private final double[] result;
    private final int[] firstIndices;
    private final int[] secondIndices;
    private final int resultLength;
    private static final int[] INFINITE_B_1;
    private static final int[] INFINITE_B_0;
    private static final int[] INFINITE_C;
    
    public IndirectMerger(final DoubleList lower, final DoubleList upper, final boolean excludeUpper, final boolean excludeLower) {
        double d = Double.NaN;
        final int size = lower.size();
        final int size2 = upper.size();
        final int i = size + size2;
        final double tail = lower.getDouble(size - 1);
        final double head = lower.getDouble(0);
        if (head == Double.NEGATIVE_INFINITY && tail == Double.POSITIVE_INFINITY && !excludeUpper && !excludeLower && (size == 2 || size == 4)) {
            this.result = upper.toDoubleArray();
            this.resultLength = upper.size();
            if (size == 2) {
                this.firstIndices = IndirectMerger.INFINITE_B_0;
            }
            else {
                this.firstIndices = IndirectMerger.INFINITE_B_1;
            }
            this.secondIndices = IndirectMerger.INFINITE_C;
            return;
        }
        this.result = new double[i];
        this.firstIndices = new int[i];
        this.secondIndices = new int[i];
        final boolean flag = !excludeUpper;
        final boolean flag2 = !excludeLower;
        int i2 = 0;
        int i3 = 0;
        int i4 = 0;
        while (true) {
            final boolean flag3 = i3 >= size;
            final boolean flag4 = i4 >= size2;
            if (flag3 && flag4) {
                break;
            }
            final boolean flag5 = !flag3 && (flag4 || lower.getDouble(i3) < upper.getDouble(i4) + 1.0E-7);
            if (flag5) {
                ++i3;
                if (flag) {
                    if (i4 == 0) {
                        continue;
                    }
                    if (flag4) {
                        continue;
                    }
                }
            }
            else {
                ++i4;
                if (flag2) {
                    if (i3 == 0) {
                        continue;
                    }
                    if (flag3) {
                        continue;
                    }
                }
            }
            final int i5 = i3 - 1;
            final int i6 = i4 - 1;
            final double d2 = flag5 ? lower.getDouble(i5) : upper.getDouble(i6);
            if (d < d2 - 1.0E-7) {
                this.firstIndices[i2] = i5;
                this.secondIndices[i2] = i6;
                this.result[i2] = d2;
                ++i2;
                d = d2;
            }
            else {
                this.firstIndices[i2 - 1] = i5;
                this.secondIndices[i2 - 1] = i6;
            }
        }
        this.resultLength = Math.max(1, i2);
    }
    
    @Override
    public boolean forMergedIndexes(final IndexConsumer consumer) {
        for (int i = this.resultLength - 1, i2 = 0; i2 < i; ++i2) {
            if (!consumer.merge(this.firstIndices[i2], this.secondIndices[i2], i2)) {
                return false;
            }
        }
        return true;
    }
    
    @Override
    public int size() {
        return this.resultLength;
    }
    
    @Override
    public DoubleList getList() {
        return (this.resultLength <= 1) ? IndirectMerger.EMPTY : DoubleArrayList.wrap(this.result, this.resultLength);
    }
    
    static {
        EMPTY = DoubleLists.unmodifiable((DoubleList)DoubleArrayList.wrap(new double[] { 0.0 }));
        INFINITE_B_1 = new int[] { 1, 1 };
        INFINITE_B_0 = new int[] { 0, 0 };
        INFINITE_C = new int[] { 0, 1 };
    }
}
