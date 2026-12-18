/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.core;

import java.util.function.Function;
import net.minecraft.core.MappedRegistry;
import net.minecraft.resources.ResourceKey;

final class MappedRegistry$$Lambda
implements Function {
    private final MappedRegistry arg$1;
    private static transient /* synthetic */ String gXmXSSiplW = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private MappedRegistry$$Lambda(MappedRegistry mappedRegistry) {
        this.arg$1 = mappedRegistry;
    }

    public Object apply(Object object) {
        return this.arg$1.lambda$getOrCreateHolderOrThrow$2((ResourceKey)object);
    }
}

