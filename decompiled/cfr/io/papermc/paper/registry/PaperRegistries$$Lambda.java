/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry;

import io.papermc.paper.registry.PaperRegistries;
import java.util.function.Supplier;
import net.minecraft.resources.ResourceKey;

final class PaperRegistries$$Lambda
implements Supplier {
    private final ResourceKey arg$1;
    private static transient /* synthetic */ String VPasyKkWXY = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private PaperRegistries$$Lambda(ResourceKey resourceKey) {
        this.arg$1 = resourceKey;
    }

    public Object get() {
        return PaperRegistries.lambda$registryFromNms$1(this.arg$1);
    }
}

