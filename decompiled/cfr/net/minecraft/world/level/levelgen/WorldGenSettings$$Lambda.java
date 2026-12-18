/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen;

import java.util.function.BiFunction;
import net.minecraft.world.level.levelgen.WorldDimensions;
import net.minecraft.world.level.levelgen.WorldGenSettings;
import net.minecraft.world.level.levelgen.WorldOptions;

final class WorldGenSettings$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String GBvLcXazmS = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private WorldGenSettings$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new WorldGenSettings((WorldOptions)object, (WorldDimensions)object2);
    }
}

