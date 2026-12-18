/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.feature.stateproviders;

import com.mojang.datafixers.util.Function8;
import java.util.List;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.stateproviders.NoiseThresholdProvider;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

final class NoiseThresholdProvider$$Lambda
implements Function8 {
    private static transient /* synthetic */ String QAiLnEDupX = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private NoiseThresholdProvider$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4, Object object5, Object object6, Object object7, Object object8) {
        return new NoiseThresholdProvider((Long)object, (NormalNoise.NoiseParameters)object2, ((Float)object3).floatValue(), ((Float)object4).floatValue(), ((Float)object5).floatValue(), (BlockState)object6, (List)object7, (List)object8);
    }
}

