/*
 * Decompiled with CFR 0.152.
 */
package it.unimi.dsi.fastutil.objects;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.function.BinaryOperator;

final class ObjectArrayList$$Lambda
implements BinaryOperator {
    private static transient /* synthetic */ String BdvgtVbroD = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ObjectArrayList$$Lambda() {
    }

    @Override
    public Object apply(Object object, Object object2) {
        return ((ObjectArrayList)object).combine((ObjectArrayList)object2);
    }
}

