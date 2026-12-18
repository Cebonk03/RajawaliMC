/*
 * Decompiled with CFR 0.152.
 */
package it.unimi.dsi.fastutil.objects;

import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import java.util.function.BinaryOperator;

final class ReferenceOpenHashSet$$Lambda
implements BinaryOperator {
    private static transient /* synthetic */ String cvJHSVaaIi = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ReferenceOpenHashSet$$Lambda() {
    }

    @Override
    public Object apply(Object object, Object object2) {
        return ((ReferenceOpenHashSet)object).combine((ReferenceOpenHashSet)object2);
    }
}

