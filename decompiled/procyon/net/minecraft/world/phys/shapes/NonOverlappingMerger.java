// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.phys.shapes;

import it.unimi.dsi.fastutil.doubles.DoubleList;
import it.unimi.dsi.fastutil.doubles.AbstractDoubleList;

public class NonOverlappingMerger extends AbstractDoubleList implements IndexMerger
{
    private final DoubleList lower;
    private final DoubleList upper;
    private final boolean swap;
    
    protected NonOverlappingMerger(final DoubleList lower, final DoubleList upper, final boolean swap) {
        this.lower = lower;
        this.upper = upper;
        this.swap = swap;
    }
    
    @Override
    public int size() {
        return this.lower.size() + this.upper.size();
    }
    
    @Override
    public boolean forMergedIndexes(final IndexConsumer consumer) {
        return this.swap ? this.forNonSwappedIndexes((x, y, z) -> consumer.merge(y, x, z)) : this.forNonSwappedIndexes(consumer);
    }
    
    private boolean forNonSwappedIndexes(final IndexConsumer consumer) {
        final int size = this.lower.size();
        for (int i = 0; i < size; ++i) {
            if (!consumer.merge(i, -1, i)) {
                return false;
            }
        }
        for (int ix = this.upper.size() - 1, i2 = 0; i2 < ix; ++i2) {
            if (!consumer.merge(size - 1, i2, size + i2)) {
                return false;
            }
        }
        return true;
    }
    
    @Override
    public double getDouble(final int index) {
        return (index < this.lower.size()) ? this.lower.getDouble(index) : this.upper.getDouble(index - this.lower.size());
    }
    
    @Override
    public DoubleList getList() {
        return this;
    }
}
