/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.advancements.criterion;

import java.util.Optional;
import java.util.function.BiFunction;
import net.minecraft.advancements.criterion.RecipeUnlockedTrigger;
import net.minecraft.resources.ResourceKey;

final class RecipeUnlockedTrigger$TriggerInstance$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String aJmMniUAka = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private RecipeUnlockedTrigger$TriggerInstance$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new RecipeUnlockedTrigger.TriggerInstance((Optional)object, (ResourceKey)object2);
    }
}

