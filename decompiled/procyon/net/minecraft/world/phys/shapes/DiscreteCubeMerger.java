// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.phys.shapes;

import it.unimi.dsi.fastutil.doubles.DoubleList;
import com.google.common.math.IntMath;

public final class DiscreteCubeMerger implements IndexMerger
{
    private final CubePointRange result;
    private final int firstDiv;
    private final int secondDiv;
    
    DiscreteCubeMerger(final int aa, final int bb) {
        this.result = new CubePointRange((int)Shapes.lcm(aa, bb));
        final int i = IntMath.gcd(aa, bb);
        this.firstDiv = aa / i;
        this.secondDiv = bb / i;
    }
    
    @Override
    public boolean forMergedIndexes(final IndexConsumer consumer) {
        for (int i = this.result.size() - 1, i2 = 0; i2 < i; ++i2) {
            if (!consumer.merge(i2 / this.secondDiv, i2 / this.firstDiv, i2)) {
                return false;
            }
        }
        return true;
    }
    
    @Override
    public int size() {
        return this.result.size();
    }
    
    @Override
    public DoubleList getList() {
        return this.result;
    }
}
