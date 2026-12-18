/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.phys.shapes;

import com.google.common.math.IntMath;
import it.unimi.dsi.fastutil.doubles.DoubleList;
import net.minecraft.world.phys.shapes.CubePointRange;
import net.minecraft.world.phys.shapes.IndexMerger;
import net.minecraft.world.phys.shapes.Shapes;

public final class DiscreteCubeMerger
implements IndexMerger {
    private final CubePointRange result;
    private final int firstDiv;
    private final int secondDiv;
    private static transient /* synthetic */ String nltJfQHfOU = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    DiscreteCubeMerger(int aa, int bb) {
        this.result = new CubePointRange((int)Shapes.lcm(aa, bb));
        int i = IntMath.gcd(aa, bb);
        this.firstDiv = aa / i;
        this.secondDiv = bb / i;
    }

    @Override
    public boolean forMergedIndexes(IndexMerger.IndexConsumer consumer) {
        int i = this.result.size() - 1;
        for (int i1 = 0; i1 < i; ++i1) {
            if (consumer.merge(i1 / this.secondDiv, i1 / this.firstDiv, i1)) continue;
            return false;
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

