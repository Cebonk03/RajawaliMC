/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.advancements.criterion;

import java.util.function.BiFunction;
import java.util.function.Predicate;
import net.minecraft.advancements.criterion.CollectionCountsPredicate;
import net.minecraft.advancements.criterion.MinMaxBounds;

final class CollectionCountsPredicate$Entry$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String EWXjfcBpEd = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private CollectionCountsPredicate$Entry$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new CollectionCountsPredicate.Entry((Predicate)object, (MinMaxBounds.Ints)object2);
    }
}

