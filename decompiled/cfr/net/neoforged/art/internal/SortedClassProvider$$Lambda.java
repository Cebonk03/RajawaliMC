/*
 * Decompiled with CFR 0.152.
 */
package net.neoforged.art.internal;

import java.util.function.Function;
import net.neoforged.art.internal.SortedClassProvider;

final class SortedClassProvider$$Lambda
implements Function {
    private final SortedClassProvider arg$1;
    private static transient /* synthetic */ String GZkMvqJuyG = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private SortedClassProvider$$Lambda(SortedClassProvider sortedClassProvider) {
        this.arg$1 = sortedClassProvider;
    }

    public Object apply(Object object) {
        return this.arg$1.computeClassInfo((String)object);
    }
}

