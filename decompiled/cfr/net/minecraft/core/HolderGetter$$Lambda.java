/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.core;

import java.util.function.Supplier;
import net.minecraft.core.HolderGetter;
import net.minecraft.resources.ResourceKey;

final class HolderGetter$$Lambda
implements Supplier {
    private final ResourceKey arg$1;
    private static transient /* synthetic */ String XtnTLRtItA = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private HolderGetter$$Lambda(ResourceKey resourceKey) {
        this.arg$1 = resourceKey;
    }

    public Object get() {
        return HolderGetter.lambda$getOrThrow$0(this.arg$1);
    }
}

