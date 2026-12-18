/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block;

import java.util.function.BiFunction;
import net.minecraft.world.level.block.CopperGolemStatueBlock;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.state.BlockBehaviour;

final class CopperGolemStatueBlock$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String sbLZiDMaCf = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private CopperGolemStatueBlock$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new CopperGolemStatueBlock((WeatheringCopper.WeatherState)object, (BlockBehaviour.Properties)object2);
    }
}

