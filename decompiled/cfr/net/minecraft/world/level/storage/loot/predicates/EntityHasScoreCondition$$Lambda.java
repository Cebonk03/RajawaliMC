/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot.predicates;

import java.util.Map;
import java.util.function.BiFunction;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.EntityHasScoreCondition;

final class EntityHasScoreCondition$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String psAmfhAcnt = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private EntityHasScoreCondition$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new EntityHasScoreCondition((Map)object, (LootContext.EntityTarget)object2);
    }
}

