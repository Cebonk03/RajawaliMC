/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.advancements.criterion;

import java.util.function.Function;
import net.minecraft.advancements.criterion.EntitySubPredicate;

final class EntitySubPredicate$$Lambda
implements Function {
    private static transient /* synthetic */ String sRLtCYMYJO = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private EntitySubPredicate$$Lambda() {
    }

    public Object apply(Object object) {
        return ((EntitySubPredicate)object).codec();
    }
}

