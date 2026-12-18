/*
 * Decompiled with CFR 0.152.
 */
package me.lucko.spark.paper.common.platform.world;

import java.util.concurrent.Executor;
import me.lucko.spark.paper.common.SparkPlugin;

final class AsyncWorldInfoProvider$$Lambda
implements Executor {
    private final SparkPlugin arg$1;
    private static transient /* synthetic */ String MHExMOqeiL = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private AsyncWorldInfoProvider$$Lambda(SparkPlugin sparkPlugin) {
        this.arg$1 = sparkPlugin;
    }

    @Override
    public void execute(Runnable runnable) {
        this.arg$1.executeSync(runnable);
    }
}

