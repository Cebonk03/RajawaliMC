/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.carver;

import java.util.function.Function;
import net.minecraft.world.level.levelgen.carver.WorldCarver;

final class ConfiguredWorldCarver$$Lambda
implements Function {
    private static transient /* synthetic */ String LDIUzHvtcN = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ConfiguredWorldCarver$$Lambda() {
    }

    public Object apply(Object object) {
        return ((WorldCarver)object).configuredCodec();
    }
}

