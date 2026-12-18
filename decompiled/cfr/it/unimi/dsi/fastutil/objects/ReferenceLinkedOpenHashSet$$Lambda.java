/*
 * Decompiled with CFR 0.152.
 */
package it.unimi.dsi.fastutil.objects;

import it.unimi.dsi.fastutil.objects.ReferenceLinkedOpenHashSet;
import java.util.function.BinaryOperator;

final class ReferenceLinkedOpenHashSet$$Lambda
implements BinaryOperator {
    private static transient /* synthetic */ String HPGCxnULUd = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ReferenceLinkedOpenHashSet$$Lambda() {
    }

    @Override
    public Object apply(Object object, Object object2) {
        return ((ReferenceLinkedOpenHashSet)object).combine((ReferenceLinkedOpenHashSet)object2);
    }
}

