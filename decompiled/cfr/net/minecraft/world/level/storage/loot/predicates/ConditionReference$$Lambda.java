/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot.predicates;

import java.util.function.Function;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.predicates.ConditionReference;

final class ConditionReference$$Lambda
implements Function {
    private static transient /* synthetic */ String ojeIMOVkHN = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ConditionReference$$Lambda() {
    }

    public Object apply(Object object) {
        return new ConditionReference((ResourceKey)object);
    }
}

