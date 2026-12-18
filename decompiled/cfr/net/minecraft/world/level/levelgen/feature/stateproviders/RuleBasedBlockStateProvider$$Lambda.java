/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.feature.stateproviders;

import java.util.List;
import java.util.function.BiFunction;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.RuleBasedBlockStateProvider;

final class RuleBasedBlockStateProvider$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String gQfAsdkAPv = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private RuleBasedBlockStateProvider$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new RuleBasedBlockStateProvider((BlockStateProvider)object, (List)object2);
    }
}

