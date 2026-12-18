/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block;

import java.util.function.BiFunction;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.WeatheringCopperChainBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

final class WeatheringCopperChainBlock$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String IDkDtHcIVf = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private WeatheringCopperChainBlock$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new WeatheringCopperChainBlock((WeatheringCopper.WeatherState)object, (BlockBehaviour.Properties)object2);
    }
}

