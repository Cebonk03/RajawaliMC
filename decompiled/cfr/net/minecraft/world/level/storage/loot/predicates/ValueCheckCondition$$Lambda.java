/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot.predicates;

import java.util.function.BiFunction;
import net.minecraft.world.level.storage.loot.IntRange;
import net.minecraft.world.level.storage.loot.predicates.ValueCheckCondition;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;

final class ValueCheckCondition$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String MMOEBFvAaO = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ValueCheckCondition$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new ValueCheckCondition((NumberProvider)object, (IntRange)object2);
    }
}

