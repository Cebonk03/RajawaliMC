/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block;

import java.util.function.BiFunction;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.WeatheringCopperFullBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

final class WeatheringCopperFullBlock$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String jTiwNXMsJi = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private WeatheringCopperFullBlock$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new WeatheringCopperFullBlock((WeatheringCopper.WeatherState)object, (BlockBehaviour.Properties)object2);
    }
}

