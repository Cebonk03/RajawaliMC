/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen;

import com.mojang.datafixers.util.Function11;
import java.util.List;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.NoiseRouter;
import net.minecraft.world.level.levelgen.NoiseSettings;
import net.minecraft.world.level.levelgen.SurfaceRules;

final class NoiseGeneratorSettings$$Lambda
implements Function11 {
    private static transient /* synthetic */ String NPuEprZhIh = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private NoiseGeneratorSettings$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4, Object object5, Object object6, Object object7, Object object8, Object object9, Object object10, Object object11) {
        return new NoiseGeneratorSettings((NoiseSettings)object, (BlockState)object2, (BlockState)object3, (NoiseRouter)object4, (SurfaceRules.RuleSource)object5, (List)object6, (Integer)object7, (Boolean)object8, (Boolean)object9, (Boolean)object10, (Boolean)object11);
    }
}

