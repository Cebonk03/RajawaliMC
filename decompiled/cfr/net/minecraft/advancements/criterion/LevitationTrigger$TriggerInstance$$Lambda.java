/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.advancements.criterion;

import com.mojang.datafixers.util.Function3;
import java.util.Optional;
import net.minecraft.advancements.criterion.LevitationTrigger;
import net.minecraft.advancements.criterion.MinMaxBounds;

final class LevitationTrigger$TriggerInstance$$Lambda
implements Function3 {
    private static transient /* synthetic */ String lpmFeWzGbO = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private LevitationTrigger$TriggerInstance$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3) {
        return new LevitationTrigger.TriggerInstance((Optional)object, (Optional)object2, (MinMaxBounds.Ints)object3);
    }
}

