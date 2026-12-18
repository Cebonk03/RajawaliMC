/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.flat;

import java.util.function.ToIntFunction;
import net.minecraft.world.level.levelgen.flat.FlatLayerInfo;

final class FlatLevelGeneratorSettings$$Lambda
implements ToIntFunction {
    private static transient /* synthetic */ String RsVJlvXLpr = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private FlatLevelGeneratorSettings$$Lambda() {
    }

    public int applyAsInt(Object object) {
        return ((FlatLayerInfo)object).getHeight();
    }
}

