/*
 * Decompiled with CFR 0.152.
 */
package me.lucko.spark.paper.common.sampler.window;

import java.util.function.IntPredicate;
import me.lucko.spark.paper.common.sampler.window.ProfilingWindowUtils;

final class ProfilingWindowUtils$$Lambda
implements IntPredicate {
    private final int arg$1;
    private static transient /* synthetic */ String MPYVDnQVfR = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ProfilingWindowUtils$$Lambda(int n) {
        this.arg$1 = n;
    }

    @Override
    public boolean test(int n) {
        return ProfilingWindowUtils.lambda$keepHistoryBefore$0(this.arg$1, n);
    }
}

