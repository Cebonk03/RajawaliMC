/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.feature.stateproviders;

import com.mojang.datafixers.util.Function4;
import java.util.List;
import net.minecraft.world.level.levelgen.feature.stateproviders.NoiseProvider;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

final class NoiseProvider$$Lambda
implements Function4 {
    private static transient /* synthetic */ String vkKEvDacDU = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private NoiseProvider$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4) {
        return new NoiseProvider((Long)object, (NormalNoise.NoiseParameters)object2, ((Float)object3).floatValue(), (List)object4);
    }
}

