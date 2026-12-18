/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot.predicates;

import java.util.Optional;
import java.util.function.BiFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.storage.loot.predicates.LocationCheck;

final class LocationCheck$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String CyMzirYVgG = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private LocationCheck$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new LocationCheck((Optional)object, (BlockPos)object2);
    }
}

