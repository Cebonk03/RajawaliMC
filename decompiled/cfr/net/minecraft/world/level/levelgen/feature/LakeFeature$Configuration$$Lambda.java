/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.feature;

import java.util.function.BiFunction;
import net.minecraft.world.level.levelgen.feature.LakeFeature;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

final class LakeFeature$Configuration$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String URiBUPyolO = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private LakeFeature$Configuration$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new LakeFeature.Configuration((BlockStateProvider)object, (BlockStateProvider)object2);
    }
}

