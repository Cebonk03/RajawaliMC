/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.advancements.criterion;

import java.util.function.Function;
import net.minecraft.advancements.criterion.EntityTypePredicate;

final class EntityTypePredicate$$Lambda
implements Function {
    private static transient /* synthetic */ String mNRkGabITZ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private EntityTypePredicate$$Lambda() {
    }

    public Object apply(Object object) {
        return ((EntityTypePredicate)object).types();
    }
}

