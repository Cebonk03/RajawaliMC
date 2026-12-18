/*
 * Decompiled with CFR 0.152.
 */
package it.unimi.dsi.fastutil.objects;

import it.unimi.dsi.fastutil.objects.ReferenceArrayList;
import java.util.function.BinaryOperator;

final class ReferenceArrayList$$Lambda
implements BinaryOperator {
    private static transient /* synthetic */ String jkuUTRVhja = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ReferenceArrayList$$Lambda() {
    }

    @Override
    public Object apply(Object object, Object object2) {
        return ((ReferenceArrayList)object).combine((ReferenceArrayList)object2);
    }
}

