/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.core;

import java.util.function.Function;
import net.minecraft.core.HolderGetter;
import net.minecraft.resources.ResourceKey;

final class HolderGetter$Provider$$Lambda
implements Function {
    private final ResourceKey arg$1;
    private static transient /* synthetic */ String cPoJpxGnFO = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private HolderGetter$Provider$$Lambda(ResourceKey resourceKey) {
        this.arg$1 = resourceKey;
    }

    public Object apply(Object object) {
        return HolderGetter.Provider.lambda$get$1(this.arg$1, (HolderGetter)object);
    }
}

