/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot.predicates;

import java.util.function.Function;
import net.minecraft.world.level.storage.loot.predicates.InvertedLootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

final class InvertedLootItemCondition$$Lambda
implements Function {
    private static transient /* synthetic */ String DIHoKmhgEf = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private InvertedLootItemCondition$$Lambda() {
    }

    public Object apply(Object object) {
        return new InvertedLootItemCondition((LootItemCondition)object);
    }
}

