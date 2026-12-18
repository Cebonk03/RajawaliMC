/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block;

import java.util.function.Function;
import net.minecraft.world.level.block.state.BlockBehaviour;

final class WeatheringCopperBlocks$$Lambda
implements Function {
    private final Function arg$1;
    private static transient /* synthetic */ String EpjjqYYbgm = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private WeatheringCopperBlocks$$Lambda(Function function) {
        this.arg$1 = function;
    }

    public Object apply(Object object) {
        return this.arg$1.apply((BlockBehaviour.Properties)object);
    }
}

