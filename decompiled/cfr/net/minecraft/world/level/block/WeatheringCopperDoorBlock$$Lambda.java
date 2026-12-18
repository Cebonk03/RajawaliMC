/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block;

import com.mojang.datafixers.util.Function3;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.WeatheringCopperDoorBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;

final class WeatheringCopperDoorBlock$$Lambda
implements Function3 {
    private static transient /* synthetic */ String igvFwWlvSK = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private WeatheringCopperDoorBlock$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3) {
        return new WeatheringCopperDoorBlock((BlockSetType)object, (WeatheringCopper.WeatherState)object2, (BlockBehaviour.Properties)object3);
    }
}

