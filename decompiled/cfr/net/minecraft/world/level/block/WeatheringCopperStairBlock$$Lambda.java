/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block;

import com.mojang.datafixers.util.Function3;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.WeatheringCopperStairBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

final class WeatheringCopperStairBlock$$Lambda
implements Function3 {
    private static transient /* synthetic */ String TNnKLazTSy = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private WeatheringCopperStairBlock$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3) {
        return new WeatheringCopperStairBlock((WeatheringCopper.WeatherState)object, (BlockState)object2, (BlockBehaviour.Properties)object3);
    }
}

