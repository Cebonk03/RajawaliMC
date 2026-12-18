/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.advancements.criterion;

import java.util.function.Function;
import net.minecraft.advancements.criterion.MobEffectsPredicate;

final class MobEffectsPredicate$$Lambda
implements Function {
    private static transient /* synthetic */ String UPFhbszUTP = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private MobEffectsPredicate$$Lambda() {
    }

    public Object apply(Object object) {
        return ((MobEffectsPredicate)object).effectMap();
    }
}

