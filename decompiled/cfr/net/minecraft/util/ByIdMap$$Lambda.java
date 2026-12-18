/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util;

import java.util.function.IntFunction;
import net.minecraft.util.ByIdMap;

final class ByIdMap$$Lambda
implements IntFunction {
    private final IntFunction arg$1;
    private final Object arg$2;
    private static transient /* synthetic */ String jXmVWwJnQp = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ByIdMap$$Lambda(IntFunction intFunction, Object object) {
        this.arg$1 = intFunction;
        this.arg$2 = object;
    }

    public Object apply(int n) {
        return ByIdMap.lambda$sparse$0(this.arg$1, this.arg$2, n);
    }
}

