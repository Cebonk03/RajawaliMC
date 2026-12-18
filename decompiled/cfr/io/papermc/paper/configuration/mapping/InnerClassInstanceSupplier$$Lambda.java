/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.configuration.mapping;

import io.papermc.paper.configuration.mapping.InnerClassInstanceSupplier;
import java.util.function.Supplier;

final class InnerClassInstanceSupplier$$Lambda
implements Supplier {
    private final InnerClassInstanceSupplier arg$1;
    private final Class arg$2;
    private static transient /* synthetic */ String GpaUTWuvTM = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private InnerClassInstanceSupplier$$Lambda(InnerClassInstanceSupplier innerClassInstanceSupplier, Class clazz) {
        this.arg$1 = innerClassInstanceSupplier;
        this.arg$2 = clazz;
    }

    public Object get() {
        return this.arg$1.lambda$apply$0(this.arg$2);
    }
}

