/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot.predicates;

import java.util.function.Function;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;

final class LootItemRandomChanceCondition$$Lambda
implements Function {
    private static transient /* synthetic */ String xjhbRuEooJ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private LootItemRandomChanceCondition$$Lambda() {
    }

    public Object apply(Object object) {
        return new LootItemRandomChanceCondition((NumberProvider)object);
    }
}

