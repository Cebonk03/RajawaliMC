/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.feature.rootplacers;

import java.util.function.BiFunction;
import net.minecraft.world.level.levelgen.feature.rootplacers.AboveRootPlacement;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

final class AboveRootPlacement$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String MyHXtnGSES = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private AboveRootPlacement$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new AboveRootPlacement((BlockStateProvider)object, ((Float)object2).floatValue());
    }
}

