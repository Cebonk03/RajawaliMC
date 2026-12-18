/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.advancements.criterion;

import com.mojang.datafixers.util.Function4;
import java.util.Optional;
import net.minecraft.advancements.criterion.MinMaxBounds;
import net.minecraft.advancements.criterion.MobEffectsPredicate;

final class MobEffectsPredicate$MobEffectInstancePredicate$$Lambda
implements Function4 {
    private static transient /* synthetic */ String xPLsWRUyVv = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private MobEffectsPredicate$MobEffectInstancePredicate$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4) {
        return new MobEffectsPredicate.MobEffectInstancePredicate((MinMaxBounds.Ints)object, (MinMaxBounds.Ints)object2, (Optional)object3, (Optional)object4);
    }
}

