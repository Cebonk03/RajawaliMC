/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.datafixers.util.Function3;
import java.util.List;
import java.util.Optional;
import net.minecraft.world.level.levelgen.feature.SpikeFeature;
import net.minecraft.world.level.levelgen.feature.configurations.SpikeConfiguration;

final class SpikeConfiguration$$Lambda
implements Function3 {
    private static transient /* synthetic */ String SLWcpJjCpu = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private SpikeConfiguration$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3) {
        return new SpikeConfiguration((boolean)((Boolean)object), (List<SpikeFeature.EndSpike>)((List)object2), (Optional)object3);
    }
}

