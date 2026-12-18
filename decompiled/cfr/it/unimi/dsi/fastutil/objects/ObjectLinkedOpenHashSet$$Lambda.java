/*
 * Decompiled with CFR 0.152.
 */
package it.unimi.dsi.fastutil.objects;

import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenHashSet;
import java.util.function.BinaryOperator;

final class ObjectLinkedOpenHashSet$$Lambda
implements BinaryOperator {
    private static transient /* synthetic */ String eyVfzGbDGU = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ObjectLinkedOpenHashSet$$Lambda() {
    }

    @Override
    public Object apply(Object object, Object object2) {
        return ((ObjectLinkedOpenHashSet)object).combine((ObjectLinkedOpenHashSet)object2);
    }
}

