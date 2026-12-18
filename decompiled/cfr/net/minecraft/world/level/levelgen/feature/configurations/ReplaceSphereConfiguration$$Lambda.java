/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.datafixers.util.Function3;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.ReplaceSphereConfiguration;

final class ReplaceSphereConfiguration$$Lambda
implements Function3 {
    private static transient /* synthetic */ String froDdLqEob = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ReplaceSphereConfiguration$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3) {
        return new ReplaceSphereConfiguration((BlockState)object, (BlockState)object2, (IntProvider)object3);
    }
}

