// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.phys.shapes;

import it.unimi.dsi.fastutil.doubles.DoubleList;

public class IdenticalMerger implements IndexMerger
{
    private final DoubleList coords;
    
    public IdenticalMerger(final DoubleList coords) {
        this.coords = coords;
    }
    
    @Override
    public boolean forMergedIndexes(final IndexConsumer consumer) {
        for (int i = this.coords.size() - 1, i2 = 0; i2 < i; ++i2) {
            if (!consumer.merge(i2, i2, i2)) {
                return false;
            }
        }
        return true;
    }
    
    @Override
    public int size() {
        return this.coords.size();
    }
    
    @Override
    public DoubleList getList() {
        return this.coords;
    }
}
