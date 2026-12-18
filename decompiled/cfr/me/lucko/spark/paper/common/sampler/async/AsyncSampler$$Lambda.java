/*
 * Decompiled with CFR 0.152.
 */
package me.lucko.spark.paper.common.sampler.async;

import me.lucko.spark.paper.common.sampler.async.AsyncSampler;

final class AsyncSampler$$Lambda
implements Runnable {
    private final AsyncSampler arg$1;
    private static transient /* synthetic */ String rCegAAqZqT = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private AsyncSampler$$Lambda(AsyncSampler asyncSampler) {
        this.arg$1 = asyncSampler;
    }

    @Override
    public void run() {
        AsyncSampler.lambda$rotateProfilerJob$0(this.arg$1);
    }
}

