/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.core.component.predicates;

import java.util.function.Function;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.predicates.DataComponentPredicate;

final class DataComponentPredicate$Type$$Lambda
implements Function {
    private static transient /* synthetic */ String tEKEdRpEQT = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private DataComponentPredicate$Type$$Lambda() {
    }

    public Object apply(Object object) {
        return DataComponentPredicate.AnyValueType.create((DataComponentType)object);
    }
}

