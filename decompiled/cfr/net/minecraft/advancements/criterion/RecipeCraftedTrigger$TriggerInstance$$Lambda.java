/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.advancements.criterion;

import com.mojang.datafixers.util.Function3;
import java.util.List;
import java.util.Optional;
import net.minecraft.advancements.criterion.RecipeCraftedTrigger;
import net.minecraft.resources.ResourceKey;

final class RecipeCraftedTrigger$TriggerInstance$$Lambda
implements Function3 {
    private static transient /* synthetic */ String sZuvvRmtkG = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private RecipeCraftedTrigger$TriggerInstance$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3) {
        return new RecipeCraftedTrigger.TriggerInstance((Optional)object, (ResourceKey)object2, (List)object3);
    }
}

