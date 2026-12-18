/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.advancements.criterion;

import java.util.Optional;
import java.util.function.BiFunction;
import net.minecraft.advancements.criterion.LootTableTrigger;
import net.minecraft.resources.ResourceKey;

final class LootTableTrigger$TriggerInstance$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String MAkyCttbPv = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private LootTableTrigger$TriggerInstance$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new LootTableTrigger.TriggerInstance((Optional)object, (ResourceKey)object2);
    }
}

