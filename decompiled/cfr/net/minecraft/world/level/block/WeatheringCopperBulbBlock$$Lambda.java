/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block;

import java.util.function.BiFunction;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.WeatheringCopperBulbBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

final class WeatheringCopperBulbBlock$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String GXnbfGqjHC = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private WeatheringCopperBulbBlock$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new WeatheringCopperBulbBlock((WeatheringCopper.WeatherState)object, (BlockBehaviour.Properties)object2);
    }
}

