/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.core.component.predicates;

import java.util.Optional;
import java.util.function.BiFunction;
import net.minecraft.advancements.criterion.MinMaxBounds;
import net.minecraft.core.component.predicates.FireworksPredicate;

final class FireworksPredicate$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String EqddvDsdIM = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private FireworksPredicate$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new FireworksPredicate((Optional)object, (MinMaxBounds.Ints)object2);
    }
}

