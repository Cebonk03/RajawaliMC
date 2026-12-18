/*
 * Decompiled with CFR 0.152.
 */
package me.lucko.spark.paper.common.util;

import me.lucko.spark.paper.common.util.SparkThreadFactory;

final class SparkThreadFactory$$Lambda
implements Thread.UncaughtExceptionHandler {
    private static transient /* synthetic */ String jyStxcZePx = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private SparkThreadFactory$$Lambda() {
    }

    @Override
    public void uncaughtException(Thread thread, Throwable throwable) {
        SparkThreadFactory.lambda$static$0(thread, throwable);
    }
}

