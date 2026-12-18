/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot.predicates;

import java.util.Optional;
import java.util.function.BiFunction;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemEntityPropertyCondition;

final class LootItemEntityPropertyCondition$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String refyQdFlvW = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private LootItemEntityPropertyCondition$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new LootItemEntityPropertyCondition((Optional)object, (LootContext.EntityTarget)object2);
    }
}

