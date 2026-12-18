/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen;

import java.util.function.Function;
import net.minecraft.core.Holder;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings;

final class FlatLevelSource$$Lambda
implements Function {
    private final FlatLevelGeneratorSettings arg$1;
    private static transient /* synthetic */ String uVumNsSmsV = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private FlatLevelSource$$Lambda(FlatLevelGeneratorSettings flatLevelGeneratorSettings) {
        this.arg$1 = flatLevelGeneratorSettings;
    }

    public Object apply(Object object) {
        return this.arg$1.adjustGenerationSettings((Holder)object);
    }
}

