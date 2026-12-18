/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry;

import com.google.common.base.Supplier;

final class RegistryHolder$Memoized$$Lambda
implements Supplier {
    private final java.util.function.Supplier arg$1;
    private static transient /* synthetic */ String kMkKBRRzYB = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private RegistryHolder$Memoized$$Lambda(java.util.function.Supplier supplier) {
        this.arg$1 = supplier;
    }

    @Override
    public Object get() {
        return this.arg$1.get();
    }
}

