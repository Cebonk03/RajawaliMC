/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block;

import java.util.function.BiFunction;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.WeatheringLightningRodBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

final class WeatheringLightningRodBlock$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String IbkGlEhdNt = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private WeatheringLightningRodBlock$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new WeatheringLightningRodBlock((WeatheringCopper.WeatherState)object, (BlockBehaviour.Properties)object2);
    }
}

