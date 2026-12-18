/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.core;

import java.util.function.Supplier;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;

final class RegistryAccess$$Lambda
implements Supplier {
    private final ResourceKey arg$1;
    private static transient /* synthetic */ String eslLNhBzeM = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private RegistryAccess$$Lambda(ResourceKey resourceKey) {
        this.arg$1 = resourceKey;
    }

    public Object get() {
        return RegistryAccess.lambda$lookupOrThrow$0(this.arg$1);
    }
}

