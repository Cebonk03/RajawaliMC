/*
 * Decompiled with CFR 0.152.
 */
package com.google.common.collect;

import com.google.common.collect.CollectSpliterators;
import java.util.function.Consumer;
import java.util.function.Function;

final class CollectSpliterators$1$$Lambda
implements Consumer {
    private final Consumer arg$1;
    private final Function arg$2;
    private static transient /* synthetic */ String kFfVbWzZJk = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private CollectSpliterators$1$$Lambda(Consumer consumer, Function function) {
        this.arg$1 = consumer;
        this.arg$2 = function;
    }

    public void accept(Object object) {
        CollectSpliterators.1.lambda$forEachRemaining$0(this.arg$1, this.arg$2, object);
    }
}

