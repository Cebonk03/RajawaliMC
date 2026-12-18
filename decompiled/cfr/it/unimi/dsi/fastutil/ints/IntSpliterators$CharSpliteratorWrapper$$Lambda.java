/*
 * Decompiled with CFR 0.152.
 */
package it.unimi.dsi.fastutil.ints;

import it.unimi.dsi.fastutil.chars.CharConsumer;
import java.util.function.IntConsumer;

final class IntSpliterators$CharSpliteratorWrapper$$Lambda
implements CharConsumer {
    private final IntConsumer arg$1;
    private static transient /* synthetic */ String wyusslsRNe = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private IntSpliterators$CharSpliteratorWrapper$$Lambda(IntConsumer intConsumer) {
        this.arg$1 = intConsumer;
    }

    @Override
    public void accept(char c) {
        this.arg$1.accept(c);
    }
}

