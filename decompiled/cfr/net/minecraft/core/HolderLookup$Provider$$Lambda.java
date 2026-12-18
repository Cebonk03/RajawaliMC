/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.core;

import java.util.function.Supplier;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceKey;

final class HolderLookup$Provider$$Lambda
implements Supplier {
    private final ResourceKey arg$1;
    private static transient /* synthetic */ String pRMVfHCgcR = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private HolderLookup$Provider$$Lambda(ResourceKey resourceKey) {
        this.arg$1 = resourceKey;
    }

    public Object get() {
        return HolderLookup.Provider.lambda$lookupOrThrow$0(this.arg$1);
    }
}

