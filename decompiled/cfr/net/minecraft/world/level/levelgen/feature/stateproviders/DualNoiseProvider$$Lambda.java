/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.feature.stateproviders;

import com.mojang.datafixers.util.Function7;
import java.util.List;
import net.minecraft.util.InclusiveRange;
import net.minecraft.world.level.levelgen.feature.stateproviders.DualNoiseProvider;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

final class DualNoiseProvider$$Lambda
implements Function7 {
    private static transient /* synthetic */ String nhUgeUyUaN = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private DualNoiseProvider$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4, Object object5, Object object6, Object object7) {
        return new DualNoiseProvider((InclusiveRange)object, (NormalNoise.NoiseParameters)object2, ((Float)object3).floatValue(), (Long)object4, (NormalNoise.NoiseParameters)object5, ((Float)object6).floatValue(), (List)object7);
    }
}

