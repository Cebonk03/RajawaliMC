/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.advancements.criterion;

import com.mojang.datafixers.util.Function3;
import java.util.Optional;
import net.minecraft.advancements.criterion.MinMaxBounds;
import net.minecraft.advancements.criterion.TargetBlockTrigger;

final class TargetBlockTrigger$TriggerInstance$$Lambda
implements Function3 {
    private static transient /* synthetic */ String TvARHWOBnt = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private TargetBlockTrigger$TriggerInstance$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3) {
        return new TargetBlockTrigger.TriggerInstance((Optional)object, (MinMaxBounds.Ints)object2, (Optional)object3);
    }
}

