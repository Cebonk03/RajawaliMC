/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.advancements.criterion;

import java.util.function.BiFunction;
import net.minecraft.advancements.criterion.StatePropertiesPredicate;

final class StatePropertiesPredicate$PropertyMatcher$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String ZOhwKpCvLh = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private StatePropertiesPredicate$PropertyMatcher$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new StatePropertiesPredicate.PropertyMatcher((String)object, (StatePropertiesPredicate.ValueMatcher)object2);
    }
}

