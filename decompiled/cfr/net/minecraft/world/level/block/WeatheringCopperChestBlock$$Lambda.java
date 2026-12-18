/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block;

import com.mojang.datafixers.util.Function4;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.WeatheringCopperChestBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

final class WeatheringCopperChestBlock$$Lambda
implements Function4 {
    private static transient /* synthetic */ String lswDVfbHGy = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private WeatheringCopperChestBlock$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4) {
        return new WeatheringCopperChestBlock((WeatheringCopper.WeatherState)object, (SoundEvent)object2, (SoundEvent)object3, (BlockBehaviour.Properties)object4);
    }
}

