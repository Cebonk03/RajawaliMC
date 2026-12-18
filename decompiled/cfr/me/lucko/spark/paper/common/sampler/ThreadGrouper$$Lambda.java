/*
 * Decompiled with CFR 0.152.
 */
package me.lucko.spark.paper.common.sampler;

import java.util.function.Supplier;
import me.lucko.spark.paper.common.sampler.ThreadGrouper;

final class ThreadGrouper$$Lambda
implements Supplier {
    private static transient /* synthetic */ String CMerEQmQab = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ThreadGrouper$$Lambda() {
    }

    public Object get() {
        return new ThreadGrouper.AsOne();
    }
}

