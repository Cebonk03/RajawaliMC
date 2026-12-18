/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot.predicates;

import java.util.function.Function;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;

final class LootItemBlockStatePropertyCondition$$Lambda
implements Function {
    private final LootItemBlockStatePropertyCondition arg$1;
    private static transient /* synthetic */ String GcJfWLLREj = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private LootItemBlockStatePropertyCondition$$Lambda(LootItemBlockStatePropertyCondition lootItemBlockStatePropertyCondition) {
        this.arg$1 = lootItemBlockStatePropertyCondition;
    }

    public Object apply(Object object) {
        return LootItemBlockStatePropertyCondition.lambda$validate$3(this.arg$1, (String)object);
    }
}

