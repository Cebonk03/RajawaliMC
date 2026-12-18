/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.core.component.predicates;

import java.util.function.Function;
import net.minecraft.core.component.predicates.DataComponentPredicate;

final class DataComponentPredicate$TypeBase$$Lambda
implements Function {
    private static transient /* synthetic */ String WduvIUwhpA = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private DataComponentPredicate$TypeBase$$Lambda() {
    }

    public Object apply(Object object) {
        return ((DataComponentPredicate.Single)object).predicate();
    }
}

