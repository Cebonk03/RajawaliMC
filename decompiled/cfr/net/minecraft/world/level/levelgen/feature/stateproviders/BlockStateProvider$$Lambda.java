/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.feature.stateproviders;

import java.util.function.Function;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProviderType;

final class BlockStateProvider$$Lambda
implements Function {
    private static transient /* synthetic */ String vpuNHsVxDl = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private BlockStateProvider$$Lambda() {
    }

    public Object apply(Object object) {
        return ((BlockStateProviderType)object).codec();
    }
}

