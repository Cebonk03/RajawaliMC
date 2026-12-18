/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.advancements.criterion;

import java.util.Optional;
import java.util.function.BiFunction;
import net.minecraft.advancements.criterion.LightningBoltPredicate;
import net.minecraft.advancements.criterion.MinMaxBounds;

final class LightningBoltPredicate$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String kqLxHIfpfV = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private LightningBoltPredicate$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new LightningBoltPredicate((MinMaxBounds.Ints)object, (Optional)object2);
    }
}

