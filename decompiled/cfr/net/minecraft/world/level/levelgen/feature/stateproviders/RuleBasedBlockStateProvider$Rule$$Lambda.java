/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.feature.stateproviders;

import java.util.function.BiFunction;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.RuleBasedBlockStateProvider;

final class RuleBasedBlockStateProvider$Rule$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String hmYVQUgPQt = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private RuleBasedBlockStateProvider$Rule$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new RuleBasedBlockStateProvider.Rule((BlockPredicate)object, (BlockStateProvider)object2);
    }
}

