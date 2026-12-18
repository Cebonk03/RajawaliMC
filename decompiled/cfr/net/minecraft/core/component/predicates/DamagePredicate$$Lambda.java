/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.core.component.predicates;

import java.util.function.BiFunction;
import net.minecraft.advancements.criterion.MinMaxBounds;
import net.minecraft.core.component.predicates.DamagePredicate;

final class DamagePredicate$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String qSgaTonBbI = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private DamagePredicate$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new DamagePredicate((MinMaxBounds.Ints)object, (MinMaxBounds.Ints)object2);
    }
}

