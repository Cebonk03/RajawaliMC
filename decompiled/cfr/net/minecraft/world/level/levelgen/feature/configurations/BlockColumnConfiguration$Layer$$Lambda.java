/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.feature.configurations;

import java.util.function.BiFunction;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.levelgen.feature.configurations.BlockColumnConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

final class BlockColumnConfiguration$Layer$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String dVbjaYWmQL = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private BlockColumnConfiguration$Layer$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new BlockColumnConfiguration.Layer((IntProvider)object, (BlockStateProvider)object2);
    }
}

