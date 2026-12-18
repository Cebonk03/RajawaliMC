/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.data.util;

import io.papermc.paper.registry.data.util.Conversions;
import java.util.function.Supplier;
import net.minecraft.resources.RegistryOps;

final class Conversions$$Lambda
implements Supplier {
    private final RegistryOps.RegistryInfoLookup arg$1;
    private static transient /* synthetic */ String NaSUqfLara = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Conversions$$Lambda(RegistryOps.RegistryInfoLookup registryInfoLookup) {
        this.arg$1 = registryInfoLookup;
    }

    public Object get() {
        return Conversions.lambda$new$0(this.arg$1);
    }
}

