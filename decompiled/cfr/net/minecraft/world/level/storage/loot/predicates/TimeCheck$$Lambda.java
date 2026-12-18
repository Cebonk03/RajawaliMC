/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot.predicates;

import java.util.Optional;
import java.util.function.BiFunction;
import net.minecraft.world.level.storage.loot.IntRange;
import net.minecraft.world.level.storage.loot.predicates.TimeCheck;

final class TimeCheck$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String oBhEzalEAC = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private TimeCheck$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new TimeCheck((Optional)object, (IntRange)object2);
    }
}

