/*
 * Decompiled with CFR 0.152.
 */
package it.unimi.dsi.fastutil.objects;

import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import java.util.function.BinaryOperator;

final class ObjectOpenHashSet$$Lambda
implements BinaryOperator {
    private static transient /* synthetic */ String iLQPxJKZfE = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ObjectOpenHashSet$$Lambda() {
    }

    @Override
    public Object apply(Object object, Object object2) {
        return ((ObjectOpenHashSet)object).combine((ObjectOpenHashSet)object2);
    }
}

