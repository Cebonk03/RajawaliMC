/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block;

import java.util.function.BiFunction;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.WeatheringCopperGrateBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

final class WeatheringCopperGrateBlock$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String jmOzenXAAT = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private WeatheringCopperGrateBlock$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new WeatheringCopperGrateBlock((WeatheringCopper.WeatherState)object, (BlockBehaviour.Properties)object2);
    }
}

