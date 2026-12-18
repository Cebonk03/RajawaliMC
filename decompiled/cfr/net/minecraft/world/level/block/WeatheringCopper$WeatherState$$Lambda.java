/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block;

import java.util.function.ToIntFunction;
import net.minecraft.world.level.block.WeatheringCopper;

final class WeatheringCopper$WeatherState$$Lambda
implements ToIntFunction {
    private static transient /* synthetic */ String MAXYxEaFvl = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private WeatheringCopper$WeatherState$$Lambda() {
    }

    public int applyAsInt(Object object) {
        return ((Enum)((WeatheringCopper.WeatherState)object)).ordinal();
    }
}

