/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.advancements.criterion;

import java.util.Map;
import java.util.function.BiFunction;
import net.minecraft.advancements.criterion.DataComponentMatchers;
import net.minecraft.core.component.DataComponentExactPredicate;

final class DataComponentMatchers$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String ZNVdytXomm = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private DataComponentMatchers$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new DataComponentMatchers((DataComponentExactPredicate)object, (Map)object2);
    }
}

