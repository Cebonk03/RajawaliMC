/*
 * Decompiled with CFR 0.152.
 */
package net.neoforged.art.internal;

import java.util.concurrent.Callable;
import java.util.function.Function;
import net.neoforged.art.internal.AsyncHelper;

final class AsyncHelper$$Lambda
implements Callable {
    private final Function arg$1;
    private final Object arg$2;
    private static transient /* synthetic */ String eIpRSFsvXq = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private AsyncHelper$$Lambda(Function function, Object object) {
        this.arg$1 = function;
        this.arg$2 = object;
    }

    public Object call() {
        return AsyncHelper.lambda$null$2(this.arg$1, this.arg$2);
    }
}

