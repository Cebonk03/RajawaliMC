/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.advancements.criterion;

import com.mojang.datafixers.util.Function4;
import java.util.List;
import java.util.Optional;
import net.minecraft.advancements.criterion.KilledByArrowTrigger;
import net.minecraft.advancements.criterion.MinMaxBounds;

final class KilledByArrowTrigger$TriggerInstance$$Lambda
implements Function4 {
    private static transient /* synthetic */ String ADrNOrDzSL = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private KilledByArrowTrigger$TriggerInstance$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4) {
        return new KilledByArrowTrigger.TriggerInstance((Optional)object, (List)object2, (MinMaxBounds.Ints)object3, (Optional)object4);
    }
}

