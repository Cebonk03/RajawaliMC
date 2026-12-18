/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.feature;

import java.util.function.Function;
import net.minecraft.world.level.levelgen.feature.Feature;

final class ConfiguredFeature$$Lambda
implements Function {
    private static transient /* synthetic */ String YAXMCHSXIs = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ConfiguredFeature$$Lambda() {
    }

    public Object apply(Object object) {
        return ((Feature)object).configuredCodec();
    }
}

