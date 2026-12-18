/*
 * Decompiled with CFR 0.152.
 */
package me.lucko.spark.paper.common.sampler.window;

import java.util.function.IntPredicate;
import java.util.function.Predicate;

final class WindowStatisticsCollector$$Lambda
implements Predicate {
    private final IntPredicate arg$1;
    private static transient /* synthetic */ String cYuMIHVprV = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private WindowStatisticsCollector$$Lambda(IntPredicate intPredicate) {
        this.arg$1 = intPredicate;
    }

    public boolean test(Object object) {
        return this.arg$1.test((Integer)object);
    }
}

