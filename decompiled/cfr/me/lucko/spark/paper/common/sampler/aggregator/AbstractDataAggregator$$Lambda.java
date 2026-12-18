/*
 * Decompiled with CFR 0.152.
 */
package me.lucko.spark.paper.common.sampler.aggregator;

import java.util.function.IntPredicate;
import java.util.function.Predicate;
import me.lucko.spark.paper.common.sampler.aggregator.AbstractDataAggregator;
import me.lucko.spark.paper.common.sampler.node.ThreadNode;

final class AbstractDataAggregator$$Lambda
implements Predicate {
    private final IntPredicate arg$1;
    private static transient /* synthetic */ String yShPBfUcwX = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private AbstractDataAggregator$$Lambda(IntPredicate intPredicate) {
        this.arg$1 = intPredicate;
    }

    public boolean test(Object object) {
        return AbstractDataAggregator.lambda$pruneData$0(this.arg$1, (ThreadNode)object);
    }
}

