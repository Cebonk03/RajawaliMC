/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level;

import java.util.function.BiFunction;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.level.DataPackConfig;
import net.minecraft.world.level.WorldDataConfiguration;

final class WorldDataConfiguration$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String pLWHwPyzWG = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private WorldDataConfiguration$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new WorldDataConfiguration((DataPackConfig)object, (FeatureFlagSet)object2);
    }
}

