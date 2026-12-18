/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.configuration.mapping;

import io.papermc.paper.configuration.mapping.InnerClassFieldDiscoverer;
import java.util.function.Supplier;

final class InnerClassFieldDiscoverer$$Lambda
implements Supplier {
    private final Supplier arg$1;
    private static transient /* synthetic */ String tXHuiFaIlB = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private InnerClassFieldDiscoverer$$Lambda(Supplier supplier) {
        this.arg$1 = supplier;
    }

    public Object get() {
        return InnerClassFieldDiscoverer.lambda$discover$0(this.arg$1);
    }
}

