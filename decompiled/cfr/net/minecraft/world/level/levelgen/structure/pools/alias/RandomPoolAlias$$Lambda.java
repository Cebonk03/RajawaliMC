/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.structure.pools.alias;

import java.util.function.BiFunction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.levelgen.structure.pools.alias.RandomPoolAlias;

final class RandomPoolAlias$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String MaJrqHhoYW = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private RandomPoolAlias$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new RandomPoolAlias((ResourceKey)object, (WeightedList)object2);
    }
}

