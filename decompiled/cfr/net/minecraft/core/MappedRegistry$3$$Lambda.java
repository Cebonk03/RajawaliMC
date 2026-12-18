/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.core;

import java.util.Map;
import java.util.function.BiConsumer;
import net.minecraft.core.HolderSet;
import net.minecraft.core.MappedRegistry;
import net.minecraft.tags.TagKey;

final class MappedRegistry$3$$Lambda
implements BiConsumer {
    private final Map arg$1;
    private static transient /* synthetic */ String PXsEpoFaQt = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private MappedRegistry$3$$Lambda(Map map) {
        this.arg$1 = map;
    }

    public void accept(Object object, Object object2) {
        MappedRegistry.3.lambda$apply$0(this.arg$1, (TagKey)object, (HolderSet.Named)object2);
    }
}

