/*
 * Decompiled with CFR 0.152.
 */
package it.unimi.dsi.fastutil.ints;

import java.util.function.Consumer;
import java.util.function.IntConsumer;

final class IntSpliterator$$Lambda
implements IntConsumer {
    private final Consumer arg$1;
    private static transient /* synthetic */ String TEfWQgiXxm = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private IntSpliterator$$Lambda(Consumer consumer) {
        this.arg$1 = consumer;
    }

    @Override
    public void accept(int n) {
        this.arg$1.accept(n);
    }
}

