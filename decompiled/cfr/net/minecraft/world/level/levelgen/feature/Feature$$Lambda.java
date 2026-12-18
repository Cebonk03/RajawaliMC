/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.feature;

import java.util.function.Function;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;

final class Feature$$Lambda
implements Function {
    private static transient /* synthetic */ String pxpknhecUF = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Feature$$Lambda() {
    }

    public Object apply(Object object) {
        return ((ConfiguredFeature)object).config();
    }
}

